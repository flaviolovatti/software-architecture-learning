package softwarearchitecture.architecture.clean.after.domain;

/** Violação de uma regra de negócio. Não sabe nada de HTTP, de banco ou de e-mail. */
public class RegraViolada extends RuntimeException {
    public RegraViolada(String mensagem) {
        super(mensagem);
    }
}
