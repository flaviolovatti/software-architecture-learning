package softwarearchitecture.architecture.events;

/**
 * Um pedido da loja: um produto, e duas coisas que a loja só vai descobrir no caminho. O cartão do cliente pode ser
 * recusado, e o CEP pode estar fora da área das transportadoras.
 */
public record Pedido(long id, int produto, boolean cartaoRecusado, boolean semCobertura, long criadoEm) {
}
