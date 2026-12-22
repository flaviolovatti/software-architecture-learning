package softwarearchitecture.connectivity.simulator;

/**
 * O que de fato aconteceu com uma transferência dentro do banco. Só o simulador conhece o fato:
 * a plataforma recebe apenas a descrição que cada banco faz dele, no dialeto de cada um.
 */
public enum Fato {
    RECEBIDA,
    EM_PROCESSAMENTO,
    LIQUIDADA,
    REJEITADA_CONTA_INVALIDA,
    REJEITADA_CONTA_ENCERRADA,
    REJEITADA_SALDO_INSUFICIENTE,
    DEVOLVIDA
}
