package softwarearchitecture.architecture.parallelrun.after;

/** Uma linha de venda do mês. Estorno é uma linha que subtrai do vendedor. Valores em centavos. */
public record Venda(String vendedor, long centavos, boolean estorno) {
}
