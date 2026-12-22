package softwarearchitecture.connectivity.simulator;

import java.time.Duration;
import java.time.Instant;

/**
 * Relógio do simulador. Nenhum código da trilha chama {@code Instant.now()}: o tempo só anda quando o cenário
 * manda, e por isso a mesma execução produz sempre a mesma saída.
 */
public final class Relogio {

    private Instant agora;

    public Relogio(Instant inicio) {
        this.agora = inicio;
    }

    public Instant agora() {
        return agora;
    }

    public void avancar(Duration duracao) {
        if (duracao.isNegative()) {
            throw new IllegalArgumentException("o tempo não volta: " + duracao);
        }
        agora = agora.plus(duracao);
    }
}
