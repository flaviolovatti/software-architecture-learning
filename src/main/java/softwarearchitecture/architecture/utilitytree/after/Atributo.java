package softwarearchitecture.architecture.utilitytree.after;

/** Uma folha da árvore de utilidade: um atributo de qualidade com um cenário concreto e a importância para o negócio (1 a 5). */
public record Atributo(String id, String atributo, String cenario, int importancia, int dificuldade) {

    /** Risco da ATAM: quanto mais importante e mais difícil, mais atenção a arquitetura precisa. */
    public int risco() {
        return importancia * dificuldade;
    }
}
