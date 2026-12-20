package softwarearchitecture.architecture.contexts.after.integracao;

import softwarearchitecture.architecture.contexts.after.entrega.Volume;
import softwarearchitecture.architecture.contexts.after.estoque.ItemDeEstoque;

// <region translation>
/** Na fronteira de cada contexto: o fato publicado vira o modelo local, com as decisões de cada um. */
public final class Traducoes {

    private Traducoes() {
    }

    /** O estoque decide o que fazer com um livro novo: começa vazio e aceita encomenda. */
    public static ItemDeEstoque paraEstoque(LivroPublicado l) {
        return new ItemDeEstoque(l.isbn(), 0, true);
    }

    /** A entrega decide o peso embalado: livro + 120 g de caixa. O catálogo não sabe disso. */
    public static Volume paraEntrega(LivroPublicado l) {
        return new Volume(l.isbn(), l.pesoGramas() + 120);
    }
}
// </region>
