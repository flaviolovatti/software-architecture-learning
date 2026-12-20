package softwarearchitecture.architecture.contexts.after.entrega;

/** Contexto da Entrega: o que importa é o peso embalado, que não é o peso do livro. */
public record Volume(String sku, int pesoEmbaladoGramas) {
    public int freteEmCentavos() {
        return pesoEmbaladoGramas <= 500 ? 1200 : 1900;
    }
}
