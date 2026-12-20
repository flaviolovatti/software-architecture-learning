package softwarearchitecture.architecture.strangler.after;

/** Um pedido que chega ao restaurante: um id (para decidir o roteamento), o caminho e o corpo. */
public record Requisicao(String id, String caminho, String corpo) {
}
