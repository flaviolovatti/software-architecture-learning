package softwarearchitecture.connectivity.webhooks.before;

import softwarearchitecture.connectivity.simulator.RequisicaoHttp;
import softwarearchitecture.connectivity.simulator.RespostaHttp;
import softwarearchitecture.connectivity.webhooks.Credito;
import softwarearchitecture.connectivity.webhooks.LojaSimulada;

import java.time.Duration;
import java.util.Map;

/** Avisa a loja na hora, dentro de quem chamou. */
public final class AvisoIngenuo {

    private final Map<String, LojaSimulada> lojas;
    private int descartados;

    public AvisoIngenuo(Map<String, LojaSimulada> lojas) {
        this.lojas = lojas;
    }

    // <region before-saida>
    /** Três tentativas seguidas, sem intervalo. Se nenhuma der certo, o aviso é descartado. Devolve o tempo gasto. */
    public Duration avisar(Credito c) {
        Duration gasto = Duration.ZERO;
        for (int tentativa = 1; tentativa <= 3; tentativa++) {
            RespostaHttp r = lojas.get(c.conta()).receber(new RequisicaoHttp(Map.of("X-Evento", c.id()), c.corpo()));
            gasto = gasto.plus(r.demora());
            if (r.sucesso()) return gasto;
        }
        descartados++;                         // só um log: ninguém vai reenviar
        return gasto;
    }
    // </region>

    public int descartados() {
        return descartados;
    }
}
