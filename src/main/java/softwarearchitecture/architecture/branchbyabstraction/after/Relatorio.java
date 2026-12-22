package softwarearchitecture.architecture.branchbyabstraction.after;

import softwarearchitecture.architecture.branchbyabstraction.Pedido;

import java.util.List;

/** Outro chamador. Continua no legado por um tempo, porque a regra de arredondamento precisa de decisão de negócio. */
public final class Relatorio {

    private final MotorDePrecos precos;

    public Relatorio(MotorDePrecos precos) {
        this.precos = precos;
    }

    public long faturamento(List<Pedido> pedidos) {
        return pedidos.stream().mapToLong(precos::total).sum();
    }
}
