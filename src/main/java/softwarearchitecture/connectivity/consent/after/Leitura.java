package softwarearchitecture.connectivity.consent.after;

/** O resultado de uma tentativa de leitura: o dado, ou por que não. */
public record Leitura(boolean lida, boolean chamouOBanco, String detalhe) {

    @Override
    public String toString() {
        return (lida ? "lido: " : chamouOBanco ? "recusado pelo banco: " : "negado sem chamar o banco: ") + detalhe;
    }
}
