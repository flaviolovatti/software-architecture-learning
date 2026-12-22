package softwarearchitecture.architecture.events.before;

import softwarearchitecture.architecture.events.Broker;
import softwarearchitecture.architecture.events.Fluxo;
import softwarearchitecture.architecture.events.Pedido;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Antes: coreografia. Cada serviço ouve o evento do anterior, faz a sua parte e publica o próprio evento. Ninguém
 * coordena: a ordem dos passos está nas assinaturas, espalhada pelos quatro serviços. O serviço de pedidos só monta
 * um painel com o último evento que ouviu.
 *
 * A entrega entrou depois, com a recusa por CEP. Quem a adicionou lembrou do estorno no pagamento e esqueceu de
 * liberar o estoque.
 */
public final class Coreografia implements Fluxo {

    private static final Map<String, String> STATUS = new HashMap<>(Map.of(
            "PedidoCriado", "criado",
            "EstoqueReservado", "reservado",
            "PagamentoAprovado", "pago",
            "PedidoDespachado", "concluído",
            "EstoqueEsgotado", "cancelado",
            "PagamentoRecusado", "cancelado",
            "EntregaRecusada", "cancelado"));
    private static final List<String> ORDEM = List.of("PedidoCriado", "EstoqueReservado", "PagamentoAprovado",
            "PedidoDespachado", "EstoqueEsgotado", "PagamentoRecusado", "EntregaRecusada");

    private final Broker b;
    private final Map<Long, String> painel = new HashMap<>();
    private final Map<Long, List<String>> historia = new HashMap<>();

    public Coreografia(Servicos s) {
        this.b = s.broker();
        // <region before>
        // Estoque: reserva quando o pedido é criado, devolve quando o pagamento é recusado
        b.assinar("Estoque", "PedidoCriado", m -> {
            String recusa = s.estoque().reservar(m.pedido());
            b.publicar("Estoque", recusa == null ? "EstoqueReservado" : "EstoqueEsgotado", m.pedido(), recusa);
        });
        b.assinar("Estoque", "PagamentoRecusado", m -> s.estoque().liberar(m.pedido().id()));
        // (e EntregaRecusada? quem adicionou a entrega não sabia que o estoque precisava ouvir)

        // Pagamento: cobra quando o estoque reserva, estorna quando a entrega recusa
        b.assinar("Pagamento", "EstoqueReservado", m -> {
            String recusa = s.pagamento().cobrar(m.pedido());
            b.publicar("Pagamento", recusa == null ? "PagamentoAprovado" : "PagamentoRecusado", m.pedido(), recusa);
        });
        b.assinar("Pagamento", "EntregaRecusada", m -> s.pagamento().estornar(m.pedido().id()));

        // Entrega: despacha quando o pagamento é aprovado
        b.assinar("Entrega", "PagamentoAprovado", m -> {
            String recusa = s.entrega().despachar(m.pedido());
            b.publicar("Entrega", recusa == null ? "PedidoDespachado" : "EntregaRecusada", m.pedido(), recusa);
        });

        // Notificações: o cliente sabe do fim por um de quatro eventos
        for (String fim : List.of("PedidoDespachado", "EstoqueEsgotado", "PagamentoRecusado", "EntregaRecusada")) {
            b.assinar("Notificações", fim, m -> s.notificacoes().avisar(m.pedido().id(), b.agora(),
                    m.motivo() == null ? "concluído" : m.motivo()));
        }

        // Pedidos: o painel mostra o último evento que chegou
        for (String nome : ORDEM) {
            b.assinar("Pedidos", nome, m -> {
                painel.put(m.pedido().id(), STATUS.get(nome));
                historia.get(m.pedido().id()).add(String.format("%4d s  painel: %s (%s)", b.agora(), STATUS.get(nome), nome));
            });
        }
        // </region>
    }

    @Override
    public void criar(Pedido p) {
        historia.put(p.id(), new ArrayList<>());
        b.publicar("Pedidos", "PedidoCriado", p, null);
    }

    @Override
    public void segundo(long agora) {
        // ninguém coordena, então ninguém percebe um pedido parado
    }

    @Override
    public String status(long pedido) {
        return painel.getOrDefault(pedido, "criado");
    }

    @Override
    public List<String> historia(long pedido) {
        return historia.getOrDefault(pedido, List.of());
    }
}
