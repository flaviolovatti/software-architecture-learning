package softwarearchitecture.architecture.events.after;

import softwarearchitecture.architecture.events.Broker;
import softwarearchitecture.architecture.events.Fluxo;
import softwarearchitecture.architecture.events.Mensagem;
import softwarearchitecture.architecture.events.Pedido;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Depois: orquestração. O serviço de pedidos tem uma saga por pedido, uma máquina de estados que manda um comando
 * por vez e espera a resposta. Se um passo falha, ela desfaz os anteriores, na ordem inversa. Se a resposta não vem
 * no prazo, ela repete o comando e, na terceira vez, desiste e desfaz. O despacho é a exceção: não tem desfazer,
 * então a saga só pode insistir. O resultado vira um evento, para quem só quer saber (as notificações): o cancelamento
 * é publicado quando a saga decide, sem esperar o estorno confirmar.
 */
public final class SagaDoPedido implements Fluxo {

    static final int PRAZO = 10;
    static final int ENVIOS = 3;

    enum Passo { RESERVAR, COBRAR, DESPACHAR, COMPENSAR, CONCLUIDO, CANCELADO }

    private static final Map<Passo, String> COMANDO = Map.of(
            Passo.RESERVAR, "ReservarEstoque", Passo.COBRAR, "Cobrar", Passo.DESPACHAR, "Despachar");
    private static final Map<Passo, String> QUEM = Map.of(
            Passo.RESERVAR, "estoque", Passo.COBRAR, "pagamento", Passo.DESPACHAR, "entrega");
    private static final Map<String, String> CONFIRMA = Map.of(
            "EstoqueLiberado", "LiberarEstoque", "PagamentoEstornado", "Estornar");
    private static final List<String> RESPOSTAS = List.of("EstoqueReservado", "EstoqueEsgotado", "EstoqueLiberado",
            "PagamentoAprovado", "PagamentoRecusado", "PagamentoEstornado", "PedidoDespachado", "EntregaRecusada");

    private static final class Instancia {
        final Pedido p;
        Passo passo;
        long desde;
        int envios;
        String motivo;
        final Set<String> pendentes = new LinkedHashSet<>();
        final List<String> historia = new ArrayList<>();

        Instancia(Pedido p) {
            this.p = p;
        }
    }

    private final Broker b;
    private final Map<Long, Instancia> sagas = new LinkedHashMap<>();

    public SagaDoPedido(Servicos s) {
        this.b = s.broker();
        Participantes.ligar(s);
        for (String r : RESPOSTAS) {
            b.assinar("Pedidos", r, this::responder);
        }
        b.assinar("Notificações", "PedidoConcluido", m -> s.notificacoes().avisar(m.pedido().id(), b.agora(), "concluído"));
        b.assinar("Notificações", "PedidoCancelado", m -> s.notificacoes().avisar(m.pedido().id(), b.agora(), m.motivo()));
    }

    @Override
    public void criar(Pedido p) {
        Instancia s = new Instancia(p);
        sagas.put(p.id(), s);
        avancar(s, Passo.RESERVAR);
    }

    // <region saga>
    private void responder(Mensagem m) {
        Instancia s = sagas.get(m.pedido().id());
        String r = m.nome();
        anotar(s, "recebe " + r + (m.motivo() == null ? "" : " (" + m.motivo() + ")"));
        if (s.passo == Passo.RESERVAR && r.equals("EstoqueReservado")) {
            avancar(s, Passo.COBRAR);
        } else if (s.passo == Passo.RESERVAR && r.equals("EstoqueEsgotado")) {
            terminar(s, Passo.CANCELADO, m.motivo());
            b.publicar("Pedidos", "PedidoCancelado", s.p, m.motivo());
        } else if (s.passo == Passo.COBRAR && r.equals("PagamentoAprovado")) {
            avancar(s, Passo.DESPACHAR);
        } else if (s.passo == Passo.COBRAR && r.equals("PagamentoRecusado")) {
            compensar(s, m.motivo(), "LiberarEstoque");
        } else if (s.passo == Passo.DESPACHAR && r.equals("PedidoDespachado")) {
            terminar(s, Passo.CONCLUIDO, null);
        } else if (s.passo == Passo.DESPACHAR && r.equals("EntregaRecusada")) {
            compensar(s, m.motivo(), "Estornar", "LiberarEstoque");        // desfaz na ordem inversa
        } else if (s.passo == Passo.COMPENSAR && s.pendentes.remove(CONFIRMA.get(r))) {
            if (s.pendentes.isEmpty()) {
                terminar(s, Passo.CANCELADO, s.motivo);                  // tudo desfeito
            }
        } else {
            anotar(s, "  ignora: chegou tarde, o passo agora é " + s.passo);     // atrasada ou de um reenvio
        }
    }
    // </region>

    // <region prazo>
    @Override
    public void segundo(long agora) {
        for (Instancia s : sagas.values()) {
            if (s.passo == Passo.CONCLUIDO || s.passo == Passo.CANCELADO || agora - s.desde < PRAZO) {
                continue;
            }
            if (s.passo == Passo.COMPENSAR) {
                anotar(s, "sem confirmação em " + PRAZO + " s: desfaz de novo");
                s.desde = agora;
                s.pendentes.forEach(c -> b.publicar("Pedidos", c, s.p, null));
            } else if (s.passo == Passo.DESPACHAR || s.envios < ENVIOS) {
                anotar(s, "sem resposta em " + PRAZO + " s: repete");          // o despacho não tem desfazer
                enviar(s);
            } else if (s.passo == Passo.RESERVAR) {
                compensar(s, "o estoque não respondeu", "LiberarEstoque");
            } else {
                compensar(s, "o " + QUEM.get(s.passo) + " não respondeu", "Estornar", "LiberarEstoque");
            }
        }
    }
    // </region>

    private void avancar(Instancia s, Passo passo) {
        s.passo = passo;
        s.envios = 0;
        enviar(s);
    }

    private void enviar(Instancia s) {
        s.envios++;
        s.desde = b.agora();
        anotar(s, "manda " + COMANDO.get(s.passo) + (s.envios > 1 ? " (" + s.envios + "ª vez)" : ""));
        b.publicar("Pedidos", COMANDO.get(s.passo), s.p, null);
    }

    private void compensar(Instancia s, String motivo, String... desfazer) {
        s.passo = Passo.COMPENSAR;
        s.motivo = motivo;
        s.desde = b.agora();
        anotar(s, "desfaz: " + String.join(", ", desfazer) + " (" + motivo + ")");
        for (String c : desfazer) {
            s.pendentes.add(c);
            b.publicar("Pedidos", c, s.p, null);
        }
        b.publicar("Pedidos", "PedidoCancelado", s.p, motivo);          // a decisão está tomada: o cliente já sabe
    }

    private void terminar(Instancia s, Passo fim, String motivo) {
        s.passo = fim;
        anotar(s, fim == Passo.CONCLUIDO ? "concluído" : "cancelado: " + motivo);
        if (fim == Passo.CONCLUIDO) {
            b.publicar("Pedidos", "PedidoConcluido", s.p, null);
        }
    }

    private void anotar(Instancia s, String texto) {
        s.historia.add(String.format("%4d s  %s", b.agora(), texto));
    }

    @Override
    public String status(long pedido) {
        Passo p = sagas.get(pedido).passo;
        return switch (p) {
            case CONCLUIDO -> "concluído";
            case CANCELADO -> "cancelado";
            case RESERVAR -> "reservando";
            case COBRAR -> "cobrando";
            case DESPACHAR -> "despachando";
            case COMPENSAR -> "desfazendo";
        };
    }

    @Override
    public List<String> historia(long pedido) {
        return sagas.get(pedido).historia;
    }
}
