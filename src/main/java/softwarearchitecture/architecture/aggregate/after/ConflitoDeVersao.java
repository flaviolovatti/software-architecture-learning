package softwarearchitecture.architecture.aggregate.after;

/** Outra requisição gravou o mesmo agregado depois da nossa leitura. */
public class ConflitoDeVersao extends RuntimeException {
    public ConflitoDeVersao(String id) {
        super("o evento " + id + " mudou desde a leitura");
    }
}
