package softwarearchitecture.connectivity.simulator;

import java.time.Duration;

/**
 * Cerrado: códigos numéricos, e o mesmo código muda de significado conforme a operação.
 * "02" é devolução numa transferência instantânea e "aguardando a janela" numa convencional.
 */
public final class BancoCerrado implements BancoSimulado {

    @Override
    public String nome() {
        return "Cerrado";
    }

    @Override
    public Status descrever(Fato fato, Operacao operacao) {
        return switch (fato) {
            case RECEBIDA -> new Status("00", "");
            case EM_PROCESSAMENTO -> switch (operacao) {
                case INSTANTANEA -> new Status("00", "");
                case CONVENCIONAL -> new Status("02", "aguardando janela");
            };
            case LIQUIDADA -> new Status("01", "");
            case DEVOLVIDA -> switch (operacao) {
                case INSTANTANEA -> new Status("02", "");
                case CONVENCIONAL -> new Status("04", "");
            };
            case REJEITADA_CONTA_INVALIDA -> new Status("09", "motivo=1");
            case REJEITADA_CONTA_ENCERRADA -> new Status("09", "motivo=2");
            case REJEITADA_SALDO_INSUFICIENTE -> new Status("09", "motivo=3");
        };
    }

    /** Cerrado: sem chave, mas com consulta por referência, que só enxerga a transferência 30 s depois de executada. */
    @Override
    public Capacidades capacidades() {
        return new Capacidades(false, true, Duration.ofSeconds(30));
    }
}
