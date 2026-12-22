package softwarearchitecture.architecture.branchbyabstraction.after.legado;

import softwarearchitecture.architecture.branchbyabstraction.Pedido;
import softwarearchitecture.architecture.branchbyabstraction.Precos;
import softwarearchitecture.architecture.branchbyabstraction.after.MotorDePrecos;

/** O cálculo antigo, agora atrás da costura. Não mudou uma linha da regra. */
public final class MotorLegado implements MotorDePrecos {

    @Override
    public long total(Pedido p) {
        long bruto = Precos.unitario(p.sku()) * p.quantidade();
        return "app".equals(p.canal()) ? bruto * 95 / 100 : bruto;   // o desconto é truncado
    }
}
