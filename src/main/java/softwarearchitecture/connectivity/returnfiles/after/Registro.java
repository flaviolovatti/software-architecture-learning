package softwarearchitecture.connectivity.returnfiles.after;

/** Um lançamento lido do arquivo, já no modelo da plataforma, igual para todos os bancos. */
public record Registro(String banco, long nsu, String conta, long centavos, Natureza natureza) {

    public enum Natureza {
        CREDITO,
        DEVOLUCAO
    }

    /** O NSU é único por banco: é ele que identifica o lançamento, em qualquer arquivo. */
    public String chave() {
        return banco + ":" + nsu;
    }
}
