package softwarearchitecture.connectivity.statemachine.before;

/** A transferência guarda o código do banco como veio. */
public class TransferenciaLegada {

    public final String id;
    public final String banco;
    public String status = "NOVA";

    public TransferenciaLegada(String id, String banco) {
        this.id = id;
        this.banco = banco;
    }
}
