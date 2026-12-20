package softwarearchitecture.testing.contract.after;

/** Um campo que o consumidor usa de fato: o caminho (com pontos para níveis) e o tipo que ele espera. */
public record Expectativa(String caminho, Class<?> tipo) {
}
