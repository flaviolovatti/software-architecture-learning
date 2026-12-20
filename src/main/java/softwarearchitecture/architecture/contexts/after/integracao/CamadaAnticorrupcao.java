package softwarearchitecture.architecture.contexts.after.integracao;

import softwarearchitecture.architecture.contexts.after.catalogo.Livro;

// <region acl>
/**
 * Camada anticorrupção: o único lugar que conhece o formato do fornecedor.
 * O modelo do catálogo não aprende "ti", "au" nem o código 9 de pubStatus.
 */
public final class CamadaAnticorrupcao {

    private CamadaAnticorrupcao() {
    }

    public static Livro paraCatalogo(RegistroDoFornecedor r) {
        boolean publicado = switch (r.pubStatus()) {
            case 1 -> true;
            case 0, 9 -> false;            // 0 = rascunho, 9 = fora de catálogo
            default -> throw new IllegalArgumentException("pubStatus desconhecido: " + r.pubStatus());
        };
        return new Livro(r.isbn13().replace("-", ""), r.ti().strip(), r.au().strip(), r.sinopseTxt(), publicado);
    }
}
// </region>
