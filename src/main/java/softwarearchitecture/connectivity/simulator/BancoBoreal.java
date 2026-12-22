package softwarearchitecture.connectivity.simulator;

import java.time.Duration;

/**
 * Boreal: só diz "OK" ou "ERRO". "OK" quer dizer que o pedido foi aceito, não que o dinheiro chegou:
 * a liquidação e a devolução só aparecem no arquivo de retorno do dia seguinte.
 */
public final class BancoBoreal implements BancoSimulado {

    @Override
    public String nome() {
        return "Boreal";
    }

    @Override
    public Status descrever(Fato fato, Operacao operacao) {
        return switch (fato) {
            case RECEBIDA, EM_PROCESSAMENTO, LIQUIDADA, DEVOLVIDA -> new Status("OK", "processado");
            case REJEITADA_CONTA_INVALIDA -> new Status("ERRO", "conta invalida");
            case REJEITADA_CONTA_ENCERRADA -> new Status("ERRO", "Conta encerrada");
            case REJEITADA_SALDO_INSUFICIENTE -> new Status("ERRO", "saldo insuficiente ");
        };
    }

    /** Boreal: sem chave e sem consulta. O que aconteceu só aparece no arquivo do dia seguinte. */
    @Override
    public Capacidades capacidades() {
        return new Capacidades(false, false, Duration.ZERO);
    }
}
