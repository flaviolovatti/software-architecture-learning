package softwarearchitecture.testing.load;

import softwarearchitecture.connectivity.cells.Pedido;
import softwarearchitecture.connectivity.cells.Plataforma;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.time.Duration;

/** O laço do teste: um segundo de cada vez, com o relógio do simulador, como no exemplo 17. */
public final class Rodada {

    private Rodada() {
    }

    public static Medidas rodar(SimuladorDeBancos sim, Gerador gerador, Plataforma plataforma, int segundos) {
        for (long t = 0; t < segundos; t++) {
            for (Pedido p : gerador.chegando(t)) {
                plataforma.receber(p);
            }
            plataforma.segundo(t);
            gerador.vencer(t);
            sim.relogio().avancar(Duration.ofSeconds(1));
        }
        return gerador.medidas();
    }
}
