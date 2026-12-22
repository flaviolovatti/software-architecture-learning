package softwarearchitecture.architecture.branchbyabstraction.after;

import softwarearchitecture.architecture.branchbyabstraction.Pedido;

/** Um dos chamadores. Não sabe nem se importa com qual motor calcula: recebe a costura pronta. */
public final class Checkout {

    private final MotorDePrecos precos;

    public Checkout(MotorDePrecos precos) {
        this.precos = precos;
    }

    public long finalizar(Pedido p) {
        return precos.total(p);
    }
}
