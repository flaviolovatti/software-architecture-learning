package softwarearchitecture.architecture.aggregate.after;

import softwarearchitecture.architecture.aggregate.Compra;
import softwarearchitecture.architecture.aggregate.RegraViolada;

/**
 * Candidato B: cada setor é um agregado. Dentro dele fica só a regra que precisa estar certa no mesmo
 * instante (R1, lugar no setor). Limite por CPF e cota de meia atravessam setores e ficam de fora.
 */
public final class Setor {

    private final String nome;
    private final int capacidade;
    private int vendidos;

    public Setor(String nome, int capacidade) {
        this.nome = nome;
        this.capacidade = capacidade;
    }

    // <region setor>
    public void comprar(Compra c) {
        if (vendidos + c.qtd() > capacidade)
            throw new RegraViolada("R1", "setor " + nome + " sem lugar para " + c.qtd());
        vendidos += c.qtd();
    }

    /** A compensação da política de limite por CPF devolve os lugares ao setor. */
    public void cancelar(Compra c) {
        vendidos -= c.qtd();
    }
    // </region>

    public String nome() {
        return nome;
    }

    public int vendidos() {
        return vendidos;
    }

    public Setor copia() {
        Setor s = new Setor(nome, capacidade);
        s.vendidos = vendidos;
        return s;
    }
}
