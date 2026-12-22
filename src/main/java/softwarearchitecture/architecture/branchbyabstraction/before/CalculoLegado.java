package softwarearchitecture.architecture.branchbyabstraction.before;

import softwarearchitecture.architecture.branchbyabstraction.Pedido;
import softwarearchitecture.architecture.branchbyabstraction.Precos;

/** Antes: o cálculo é uma função estática, chamada direto por quem precisa dele. */
public final class CalculoLegado {

    private CalculoLegado() {
    }

    public static long total(Pedido p) {
        long bruto = Precos.unitario(p.sku()) * p.quantidade();
        return "app".equals(p.canal()) ? bruto * 95 / 100 : bruto;   // o desconto é truncado
    }
}
