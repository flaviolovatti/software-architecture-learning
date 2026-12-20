package softwarearchitecture.architecture.contexts.before;

// <region shared>
/** Um "Produto" para a empresa inteira: catálogo, estoque e entrega leem e escrevem nos mesmos campos. */
public class Produto {
    public String isbn;
    public String titulo;
    public String autor;
    public String sinopse;      // catálogo
    public int saldo;           // estoque
    public String deposito;     // estoque
    public int pesoGramas;      // entrega
    public boolean disponivel;  // catálogo lê como "pode aparecer na loja"; estoque grava como "tem saldo"

    public Produto(String isbn, String titulo, String autor, int saldo, int pesoGramas) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.saldo = saldo;
        this.pesoGramas = pesoGramas;
        this.disponivel = true;
    }
}
// </region>
