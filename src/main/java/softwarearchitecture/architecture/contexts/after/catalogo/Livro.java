package softwarearchitecture.architecture.contexts.after.catalogo;

/** Contexto do Catálogo: o que importa é aparecer na vitrine. Não existe "saldo" nem "peso" aqui. */
public record Livro(String isbn, String titulo, String autor, String sinopse, boolean publicado) {
    public boolean apareceNaVitrine() {
        return publicado;
    }
}
