package softwarearchitecture.connectivity.simulator;

import java.time.Duration;

/**
 * Aurora: status granular, com códigos inspirados no ISO 20022 e o motivo da recusa no detalhe
 * (AC01 conta inválida, AC04 conta encerrada, AM04 saldo insuficiente).
 */
public final class BancoAurora implements BancoSimulado {

    @Override
    public String nome() {
        return "Aurora";
    }

    @Override
    public Status descrever(Fato fato, Operacao operacao) {
        return switch (fato) {
            case RECEBIDA -> new Status("RCVD", "recebido");
            case EM_PROCESSAMENTO -> new Status("ACSP", "em processamento");
            case LIQUIDADA -> new Status("ACSC", "liquidado");
            case REJEITADA_CONTA_INVALIDA -> new Status("RJCT", "AC01");
            case REJEITADA_CONTA_ENCERRADA -> new Status("RJCT", "AC04");
            case REJEITADA_SALDO_INSUFICIENTE -> new Status("RJCT", "AM04");
            case DEVOLVIDA -> new Status("RTRN", "devolvido pelo recebedor");
        };
    }

    /** Aurora: deduplica pela chave de idempotência e tem consulta imediata por referência. */
    @Override
    public Capacidades capacidades() {
        return new Capacidades(true, true, Duration.ZERO);
    }
}
