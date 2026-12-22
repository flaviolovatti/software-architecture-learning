package softwarearchitecture.connectivity.idempotency.after;

/** O que a API devolve ao cliente: a referência da transferência e o que se sabe dela. */
public record Resposta(String referencia, Situacao situacao) {

    public enum Situacao {
        /** O banco confirmou que recebeu o pedido. */
        ACEITA,
        /** O banco não respondeu: pode ter executado ou não. Não é falha, e o cliente não deve pedir de novo. */
        DESCONHECIDA
    }
}
