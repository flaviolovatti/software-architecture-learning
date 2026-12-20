package softwarearchitecture.testing.mutation.after;

/** Uma alteração mínima no código: onde, o que havia e o que passou a haver. */
public record Mutante(int numero, int linha, String original, String trocado, String codigo) {

    public String descricao() {
        return "linha " + linha + ": " + original + " → " + trocado;
    }
}
