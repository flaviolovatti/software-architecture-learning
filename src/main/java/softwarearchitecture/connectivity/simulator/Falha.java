package softwarearchitecture.connectivity.simulator;

/** O que pode dar errado na chamada ao banco. Nos dois casos, quem chamou só vê um timeout. */
public enum Falha {
    NENHUMA,
    /** O pedido se perde antes de chegar: o banco não executa. */
    PERDE_PEDIDO,
    /** O banco executa, e a resposta se perde na volta. */
    PERDE_RESPOSTA
}
