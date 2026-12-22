package softwarearchitecture.connectivity.idempotency.after;

/** A API recusa a requisição sem falar com o banco. O status é o que a resposta HTTP levaria. */
public final class RequisicaoRecusada extends RuntimeException {

    private final int status;

    public RequisicaoRecusada(int status, String motivo) {
        super(motivo);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
