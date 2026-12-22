package softwarearchitecture.architecture.branchbyabstraction.before;

import softwarearchitecture.architecture.branchbyabstraction.Pedido;

/**
 * Antes: o checkout chama o cálculo diretamente. Trocar o cálculo significa mexer aqui, na cotação,
 * no relatório e em todo lugar que chama {@link CalculoLegado#total(Pedido)}, tudo de uma vez.
 */
public final class CheckoutAcoplado {

    public long finalizar(Pedido p) {
        return CalculoLegado.total(p);
    }
}
