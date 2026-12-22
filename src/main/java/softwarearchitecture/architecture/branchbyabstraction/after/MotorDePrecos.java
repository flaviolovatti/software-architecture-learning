package softwarearchitecture.architecture.branchbyabstraction.after;

import softwarearchitecture.architecture.branchbyabstraction.Pedido;

/**
 * A costura: o único tipo que os chamadores conhecem. Por trás dela, o cálculo antigo e o novo
 * convivem no mesmo código, e cada chamador muda de um para o outro quando decidir.
 */
public interface MotorDePrecos {

    long total(Pedido pedido);
}
