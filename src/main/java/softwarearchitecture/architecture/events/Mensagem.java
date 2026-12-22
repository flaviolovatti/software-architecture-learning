package softwarearchitecture.architecture.events;

/** O que passa pelo broker: um evento ("EstoqueReservado") ou um comando ("Cobrar"), sempre sobre um pedido. */
public record Mensagem(long id, String nome, String de, Pedido pedido, String motivo) {
}
