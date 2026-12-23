package softwarearchitecture.architecture.aggregate;

/** Uma das quatro regras do show disse não. {@code regra} é R1, R2, R3 ou R4. */
public final class RegraViolada extends RuntimeException {

    private final String regra;

    public RegraViolada(String regra, String mensagem) {
        super(mensagem);
        this.regra = regra;
    }

    public String regra() {
        return regra;
    }
}
