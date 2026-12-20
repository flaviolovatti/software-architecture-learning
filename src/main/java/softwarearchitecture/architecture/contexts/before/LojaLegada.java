package softwarearchitecture.architecture.contexts.before;

/** Os três módulos da loja trabalhando sobre o mesmo Produto. */
public class LojaLegada {

    // <region before>
    /** Catálogo: mostra na vitrine o que está "disponível". */
    public boolean aparecenaVitrine(Produto p) {
        return p.disponivel;
    }

    /** Estoque: baixa o saldo e marca como indisponível quando zera. */
    public void baixar(Produto p, int quantidade) {
        p.saldo -= quantidade;
        p.disponivel = p.saldo > 0;           // o estoque decide, sem saber, o que o catálogo mostra
    }

    /** Entrega: o frete por faixa de peso. */
    public int freteEmCentavos(Produto p) {
        return p.pesoGramas <= 500 ? 1200 : 1900;
    }
    // </region>
}
