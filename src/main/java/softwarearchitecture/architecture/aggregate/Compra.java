package softwarearchitecture.architecture.aggregate;

/** Um pedido de compra: quem (CPF), onde (setor), quantos ingressos e quantos deles são meia-entrada. */
public record Compra(int n, String cpf, String setor, int qtd, int meias) {
}
