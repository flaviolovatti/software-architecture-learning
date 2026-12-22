package softwarearchitecture.connectivity.cells;

/**
 * Uma transferência pedida por uma loja. A loja espera até {@link Lojas#PRAZO} segundos; depois disso, desiste e
 * repete o pedido uma vez. {@code repeticao} marca essa segunda chance.
 */
public record Pedido(long id, String loja, String banco, long chegouEm, boolean repeticao) {

    /** O último segundo em que concluir ainda serve à loja. */
    public long prazo() {
        return chegouEm + Lojas.PRAZO;
    }
}
