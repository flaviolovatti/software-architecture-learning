package softwarearchitecture.architecture.contexts;

import softwarearchitecture.architecture.contexts.after.catalogo.Livro;
import softwarearchitecture.architecture.contexts.after.entrega.Volume;
import softwarearchitecture.architecture.contexts.after.estoque.ItemDeEstoque;
import softwarearchitecture.architecture.contexts.after.integracao.CamadaAnticorrupcao;
import softwarearchitecture.architecture.contexts.after.integracao.LivroPublicado;
import softwarearchitecture.architecture.contexts.after.integracao.RegistroDoFornecedor;
import softwarearchitecture.architecture.contexts.after.integracao.Traducoes;
import softwarearchitecture.architecture.contexts.before.LojaLegada;
import softwarearchitecture.architecture.contexts.before.Produto;
import softwarearchitecture.common.Console;

/**
 * DDD estratégico: contextos delimitados e camada anticorrupção.
 * Cenário: uma livraria online, onde "livro" significa coisas diferentes para catálogo, estoque e entrega.
 */
public final class ContextsDemo {

    public static void main(String[] args) {
        cenario1ModeloCompartilhado();
        cenario2ContextosSeparados();
        cenario3MudancaLocal();
        cenario4Anticorrupcao();
    }

    private static void cenario1ModeloCompartilhado() {
        Console.title("1. Modelo único: o estoque zera e o livro some da vitrine");
        LojaLegada loja = new LojaLegada();
        Produto p = new Produto("9788535902778", "Dom Casmurro", "Machado de Assis", 1, 310);
        Console.say("na vitrine antes da última venda: %s", loja.aparecenaVitrine(p));
        loja.baixar(p, 1);
        Console.say("saldo = %d → na vitrine: %s", p.saldo, loja.aparecenaVitrine(p));
        Console.say("o campo 'disponivel' significa 'tem saldo' para o estoque e 'pode ser exibido' para o catálogo.");
        Console.say("resultado: a página do livro, as avaliações e o link do Google saem do ar por falta de saldo.");
    }

    private static void cenario2ContextosSeparados() {
        Console.title("2. Contextos separados: cada um com o seu modelo, ligados por um fato publicado");
        LivroPublicado fato = new LivroPublicado("9788535902778", "Dom Casmurro", 310);
        Livro livro = new Livro(fato.isbn(), fato.titulo(), "Machado de Assis", "…", true);
        ItemDeEstoque item = Traducoes.paraEstoque(fato);
        Volume volume = Traducoes.paraEntrega(fato);
        Console.say("catálogo: %s, na vitrine = %s", livro.titulo(), livro.apareceNaVitrine());
        Console.say("estoque: sku %s, saldo %d, pode vender = %s (aceita encomenda)", item.sku(), item.saldo(), item.podeVender());
        Console.say("entrega: peso embalado %d g → frete %s", volume.pesoEmbaladoGramas(), Console.brl(volume.freteEmCentavos()));
        ItemDeEstoque zerado = new ItemDeEstoque(fato.isbn(), 1, false);
        zerado.baixar(1);
        Console.say("estoque sem saldo e sem encomenda: pode vender = %s, e o catálogo continua com na vitrine = %s",
                zerado.podeVender(), livro.apareceNaVitrine());
    }

    private static void cenario3MudancaLocal() {
        Console.title("3. Uma mudança que só interessa à entrega fica na entrega");
        Console.say("pedido: o frete passa a considerar 120 g de embalagem.");
        Console.say("modelo único: acrescenta/ajusta campo em Produto → catálogo, estoque e entrega recompilam e retestam.");
        Volume antes = new Volume("9788535902778", 420);
        Volume depois = Traducoes.paraEntrega(new LivroPublicado("9788535902778", "Dom Casmurro", 420));
        Console.say("contextos: só a tradução mudou → um livro de 420 g passa de %s para %s", Console.brl(antes.freteEmCentavos()), Console.brl(depois.freteEmCentavos()));
    }

    private static void cenario4Anticorrupcao() {
        Console.title("4. Camada anticorrupção: o formato do fornecedor fica do lado de fora");
        RegistroDoFornecedor[] arquivo = {
                new RegistroDoFornecedor("978-85-359-0277-8", "  Dom Casmurro ", " Machado de Assis ", 1, "Bentinho e Capitu."),
                new RegistroDoFornecedor("978-85-8086-123-1", "Rascunho de Obra", "Autor Novo", 0, ""),
                new RegistroDoFornecedor("978-85-0000-000-0", "Título Antigo", "Autor Antigo", 9, ""),
        };
        for (RegistroDoFornecedor r : arquivo) {
            Livro l = CamadaAnticorrupcao.paraCatalogo(r);
            Console.say("pubStatus=%d → \"%s\" de %s, isbn %s, publicado = %s", r.pubStatus(), l.titulo(), l.autor(), l.isbn(), l.publicado());
        }
        try {
            CamadaAnticorrupcao.paraCatalogo(new RegistroDoFornecedor("978-0-0", "X", "Y", 7, ""));
        } catch (IllegalArgumentException e) {
            Console.say("código novo do fornecedor → a camada falha na fronteira: %s", e.getMessage());
        }
    }

    private ContextsDemo() {
    }
}
