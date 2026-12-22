package softwarearchitecture.testing.simulation;

import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro;
import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro.Resolucao;
import softwarearchitecture.connectivity.idempotency.after.RegistroDeIdempotencia;
import softwarearchitecture.connectivity.idempotency.after.RegistroDeIdempotencia.Reserva;
import softwarearchitecture.connectivity.idempotency.after.RequisicaoRecusada;
import softwarearchitecture.connectivity.idempotency.after.Resposta;
import softwarearchitecture.connectivity.idempotency.after.Resposta.Situacao;
import softwarearchitecture.connectivity.simulator.Operacao;
import softwarearchitecture.connectivity.simulator.PedidoDeTransferencia;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * O serviço do exemplo 12 depois de uma refatoração que parece inofensiva: "enquanto não resolve, nada muda".
 * A linha que reiniciava a janela depois de um reenvio sem resposta sumiu. Tudo o mais é igual.
 */
public final class ComRegressao implements Transferencias {

    private record Pendente(String chave, String banco, PedidoDeTransferencia pedido, Instant semRespostaDesde) {
    }

    private final RegistroDeIdempotencia registro = new RegistroDeIdempotencia();
    private final ConectorSeguro conector;
    private final List<Pendente> pendentes = new ArrayList<>();

    public ComRegressao(SimuladorDeBancos sim) {
        this.conector = new ConectorSeguro(sim);
    }

    @Override
    public Resposta transferir(String chave, String banco, String destino, long centavos) {
        String impressao = banco + "|" + destino + "|" + centavos;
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
            case Reserva.Repetida rep -> rep.resposta();
            case Reserva.EmAndamento e -> throw new RequisicaoRecusada(409, "a primeira requisição com esta chave ainda não terminou");
            case Reserva.ChaveReutilizada c -> throw new RequisicaoRecusada(422, "chave já usada com outro pedido");
        };
    }

    @Override
    public Map<String, Resolucao> resolverPendentes() {
        Map<String, Resolucao> resultado = new LinkedHashMap<>();
        for (int i = 0; i < pendentes.size(); i++) {
            Pendente p = pendentes.get(i);
            Resolucao res = conector.resolver(p.banco(), p.pedido(), p.semRespostaDesde());
            resultado.put(p.pedido().referencia(), res);
            // <region regressao>
            switch (res) {
                case ENCONTRADA, REENVIADA -> {
                    registro.concluir(p.chave(), new Resposta(p.pedido().referencia(), Situacao.ACEITA));
                    pendentes.remove(i--);
                }
                case AINDA_DESCONHECIDA, AGUARDA_JANELA, AGUARDA_ARQUIVO -> { }    // enquanto não resolve, nada muda
            }
            // </region>
        }
        return resultado;
    }
}
