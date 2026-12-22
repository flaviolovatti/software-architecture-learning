package softwarearchitecture.connectivity.idempotency.after;

import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro.Resolucao;
import softwarearchitecture.connectivity.idempotency.after.RegistroDeIdempotencia.Reserva;
import softwarearchitecture.connectivity.idempotency.after.Resposta.Situacao;
import softwarearchitecture.connectivity.simulator.Operacao;
import softwarearchitecture.connectivity.simulator.PedidoDeTransferencia;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A API de transferências: idempotente na entrada e honesta sobre o que não sabe na saída. */
public final class ServicoDeTransferencias {

    private record Pendente(String chave, String banco, PedidoDeTransferencia pedido, Instant semRespostaDesde) {
    }

    private final RegistroDeIdempotencia registro = new RegistroDeIdempotencia();
    private final ConectorSeguro conector;
    private final List<Pendente> pendentes = new ArrayList<>();

    public ServicoDeTransferencias(ConectorSeguro conector) {
        this.conector = conector;
    }

    // <region servico>
    public Resposta transferir(String chave, String banco, String destino, long centavos) {
        String impressao = banco + "|" + destino + "|" + centavos;      // o que define "o mesmo pedido"
        return switch (registro.reservar(chave, impressao)) {
            case Reserva.Nova n -> {
                PedidoDeTransferencia pedido = new PedidoDeTransferencia(n.referencia(), destino, centavos, Operacao.INSTANTANEA, null);
                Resposta r = conector.enviar(banco, pedido);
                registro.concluir(chave, r);
                if (r.situacao() == Situacao.DESCONHECIDA) {
                    pendentes.add(new Pendente(chave, banco, pedido, conector.agora()));
                }
                yield r;
            }
            case Reserva.Repetida rep -> rep.resposta();                 // a mesma resposta, sem falar com o banco
            case Reserva.EmAndamento e -> throw new RequisicaoRecusada(409, "a primeira requisição com esta chave ainda não terminou");
            case Reserva.ChaveReutilizada c -> throw new RequisicaoRecusada(422, "chave já usada com outro pedido");
        };
    }

    /** Roda de tempos em tempos: tenta resolver cada DESCONHECIDA e atualiza a resposta guardada na chave. */
    public Map<String, Resolucao> resolverPendentes() {
        Map<String, Resolucao> resultado = new LinkedHashMap<>();
        for (int i = 0; i < pendentes.size(); i++) {
            Pendente p = pendentes.get(i);
            Resolucao res = conector.resolver(p.banco(), p.pedido(), p.semRespostaDesde());
            resultado.put(p.pedido().referencia(), res);
            switch (res) {
                case ENCONTRADA, REENVIADA -> {
                    registro.concluir(p.chave(), new Resposta(p.pedido().referencia(), Situacao.ACEITA));
                    pendentes.remove(i--);
                }
                case AINDA_DESCONHECIDA -> pendentes.set(i, new Pendente(p.chave(), p.banco(), p.pedido(), conector.agora()));
                case AGUARDA_JANELA, AGUARDA_ARQUIVO -> { }
            }
        }
        return resultado;
    }
    // </region>

    /** Só para a demo: dá acesso ao registro para mostrar duas requisições simultâneas sem usar threads. */
    public RegistroDeIdempotencia registro() {
        return registro;
    }
}
