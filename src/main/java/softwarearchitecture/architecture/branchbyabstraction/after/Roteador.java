package softwarearchitecture.architecture.branchbyabstraction.after;

import softwarearchitecture.architecture.branchbyabstraction.Pedido;

/**
 * Fica entre o chamador e os dois motores. Para cada pedido, a flag do chamador decide quem calcula.
 * Usa um hash do id do pedido, então o mesmo pedido cai sempre no mesmo motor.
 */
public final class Roteador implements MotorDePrecos {

    private final String chamador;
    private final Flags flags;
    private final MotorDePrecos legado;
    private final MotorDePrecos novo;

    public Roteador(String chamador, Flags flags, MotorDePrecos legado, MotorDePrecos novo) {
        this.chamador = chamador;
        this.flags = flags;
        this.legado = legado;
        this.novo = novo;
    }

    @Override
    public long total(Pedido p) {
        boolean vaiParaONovo = Math.floorMod(p.id().hashCode(), 100) < flags.de(chamador);
        return vaiParaONovo ? novo.total(p) : legado.total(p);
    }
}
