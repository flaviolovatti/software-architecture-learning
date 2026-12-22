package softwarearchitecture.connectivity.statemachine.after.dominio;

/** Por que o banco recusou, no vocabulário da plataforma. O motivo decide se vale reenviar. */
public enum MotivoDeRecusa {
    CONTA_INVALIDA, CONTA_ENCERRADA, SALDO_INSUFICIENTE;

    public boolean podeReenviar() {
        return switch (this) {
            case SALDO_INSUFICIENTE -> true;              // a conta de origem pode receber saldo e tentar de novo
            case CONTA_INVALIDA, CONTA_ENCERRADA -> false; // reenviar só repete a recusa
        };
    }
}
