package softwarearchitecture.connectivity.simulator;

/** O banco não respondeu a tempo. Não diz se a transferência foi executada. */
public final class TempoEsgotado extends RuntimeException {

    public TempoEsgotado(String banco, String referencia) {
        super(banco + " não respondeu sobre " + referencia);
    }
}
