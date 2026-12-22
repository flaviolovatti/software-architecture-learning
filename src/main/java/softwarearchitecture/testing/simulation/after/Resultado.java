package softwarearchitecture.testing.simulation.after;

/**
 * O que uma semente produziu: a carga, quantas respostas se perderam, e a primeira invariante quebrada, se houver.
 *
 * @param violacao   a invariante quebrada, ou {@code null} se todas valeram
 * @param culpada    a referência da transferência que a quebrou
 */
public record Resultado(long semente, double chanceDeFalha, int transferencias, int semResposta,
                        String violacao, String culpada, Rastro rastro) {

    public boolean passou() {
        return violacao == null;
    }
}
