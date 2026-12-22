package softwarearchitecture.connectivity.simulator;

/** Um arquivo como o banco o deixa na caixa postal: um nome e um conteúdo. */
public record Arquivo(String nome, String conteudo) {

    /** O mesmo conteúdo com outro nome, como num reenvio. */
    public Arquivo renomeado(String novoNome) {
        return new Arquivo(novoNome, conteudo);
    }
}
