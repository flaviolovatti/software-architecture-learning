package softwarearchitecture.architecture.parallelrun.after;

import java.util.List;

/** A decisão de corte: só libera depois de um número de rodadas seguidas sem nenhuma divergência. */
public final class PortaDeCorte {

    private final int rodadasLimpasExigidas;

    public PortaDeCorte(int rodadasLimpasExigidas) {
        this.rodadasLimpasExigidas = rodadasLimpasExigidas;
    }

    public boolean liberada(List<Rodada> rodadas) {
        if (rodadas.size() < rodadasLimpasExigidas) return false;
        return rodadas.subList(rodadas.size() - rodadasLimpasExigidas, rodadas.size())
                .stream().allMatch(r -> r.divergentes() == 0);
    }
}
