package softwarearchitecture.connectivity.cells;

import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.time.Duration;
import java.util.function.LongConsumer;

/** O motor: um segundo de cada vez, sem threads, com o relógio do simulador. */
public final class Simulacao {

    private Simulacao() {
    }

    public static void rodar(SimuladorDeBancos sim, Lojas lojas, Plataforma plataforma, LongConsumer roteiro) {
        for (long t = 0; t < lojas.duracao(); t++) {
            roteiro.accept(t);
            for (Pedido p : lojas.chegando(t)) {
                plataforma.receber(p);
            }
            plataforma.segundo(t);
            lojas.vencer(t);
            sim.relogio().avancar(Duration.ofSeconds(1));
        }
    }
}
