package softwarearchitecture.connectivity.statemachine.after.dominio;

/** O que aconteceu com um retorno de banco. */
public enum Efeito {
    /** O estado andou (inclusive pulando etapas). */
    APLICADO,
    /** Repetido ou atrasado: o estado já passou por ali. Não é erro e não muda nada. */
    IGNORADO,
    /** Contradiz o que já aconteceu, como liquidada e depois rejeitada. Nada muda e vai para análise. */
    CONFLITO,
    /** O banco mandou um código que a fronteira não sabe traduzir. Nada muda e vai para análise. */
    SEM_TRADUCAO
}
