package softwarearchitecture.testing.mutation.after;

/** Um teste de tabela: dado o peso e o tipo, o frete esperado em centavos. */
public record Caso(String nome, int pesoGramas, boolean expresso, long esperado) {
}
