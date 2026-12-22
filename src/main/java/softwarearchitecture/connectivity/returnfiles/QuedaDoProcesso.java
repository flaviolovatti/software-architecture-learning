package softwarearchitecture.connectivity.returnfiles;

/**
 * O processo morreu no meio do trabalho: deploy, falta de memória, máquina reiniciada.
 * É um {@link Error} de propósito: nenhum {@code catch (Exception e)} do importador a pega, como na vida real.
 */
public final class QuedaDoProcesso extends Error {

    public QuedaDoProcesso() {
        super("o processo caiu", null, false, false);
    }
}
