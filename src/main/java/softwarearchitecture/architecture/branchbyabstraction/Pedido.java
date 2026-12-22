package softwarearchitecture.architecture.branchbyabstraction;

/** Um pedido: o que os chamadores enviam ao motor de preços. Valores sempre em centavos. */
public record Pedido(String id, String sku, int quantidade, String canal) {
}
