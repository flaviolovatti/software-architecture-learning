package softwarearchitecture.connectivity.simulator;

import java.time.Duration;

/**
 * A resposta de um endpoint e quanto tempo ele levou para dá-la. O relógio é do simulador, então a demora
 * é informada em vez de medida.
 */
public record RespostaHttp(int status, Duration demora) {

    public boolean sucesso() {
        return status / 100 == 2;
    }
}
