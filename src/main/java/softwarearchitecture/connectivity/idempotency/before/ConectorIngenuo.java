package softwarearchitecture.connectivity.idempotency.before;

import softwarearchitecture.connectivity.simulator.Operacao;
import softwarearchitecture.connectivity.simulator.PedidoDeTransferencia;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.connectivity.simulator.TempoEsgotado;

/** A API e o conector sem idempotência: cada chamada é uma transferência nova, e timeout é falha. */
public final class ConectorIngenuo {

    private final SimuladorDeBancos sim;
    private int sequencia;

    public ConectorIngenuo(SimuladorDeBancos sim) {
        this.sim = sim;
    }

    // <region before>
    /** Uma referência nova a cada chamada da API, e o timeout tratado como falha: tenta de novo. */
    public String transferir(String banco, String destino, long centavos) {
        String referencia = "TRF-" + (++sequencia);
        PedidoDeTransferencia pedido = new PedidoDeTransferencia(referencia, destino, centavos, Operacao.INSTANTANEA, null);
        for (int tentativa = 1; ; tentativa++) {
            try {
                sim.enviar(banco, pedido);
                return referencia;
            } catch (TempoEsgotado e) {
                if (tentativa == 3) throw e;           // o app mostra "falhou" e o cliente tenta de novo
            }
        }
    }

    /** A versão "cuidadosa": consulta antes de reenviar, e acredita no "não encontrei". */
    public String transferirConsultando(String banco, String destino, long centavos) {
        String referencia = "TRF-" + (++sequencia);
        PedidoDeTransferencia pedido = new PedidoDeTransferencia(referencia, destino, centavos, Operacao.INSTANTANEA, null);
        try {
            sim.enviar(banco, pedido);
        } catch (TempoEsgotado e) {
            if (sim.consultar(banco, referencia).isEmpty()) {
                sim.enviar(banco, pedido);             // "não encontrei" logo depois do timeout não quer dizer "não executei"
            }
        }
        return referencia;
    }
    // </region>
}
