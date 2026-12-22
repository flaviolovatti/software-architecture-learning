package softwarearchitecture.architecture.parallelrun.after;

import java.util.List;

/**
 * O resultado de uma execução paralela. Iguais e toleradas são normais; divergentes são o que bloqueia o corte.
 * A tolerância é de 1 centavo por linha de venda do vendedor, o arredondamento que dá para explicar.
 */
public record Rodada(int numero, int iguais, int toleradas, List<Resultado> divergencias) {

    public int divergentes() {
        return divergencias.size();
    }
}
