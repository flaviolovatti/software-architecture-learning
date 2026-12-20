package softwarearchitecture.testing.mutation.before;

import softwarearchitecture.testing.mutation.after.Frete;

/** O ponto de partida: a cobertura de linhas diz que o código foi executado, não que foi verificado. */
public final class CoberturaEnganosa {

    private CoberturaEnganosa() {
    }

    // <region before>
    // Este "teste" passa por todas as linhas de Frete.calcular, ou seja, 100% de cobertura:
    public static void testeQueExecutaTudo() {
        Frete.calcular(100, false);
        Frete.calcular(1000, true);
        Frete.calcular(9000, false);
        // ...e não confere nada. Se o cálculo estivesse errado, ele continuaria verde.
    }
    // </region>
}
