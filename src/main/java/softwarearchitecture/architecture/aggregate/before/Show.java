package softwarearchitecture.architecture.aggregate.before;

import softwarearchitecture.architecture.aggregate.Compra;
import softwarearchitecture.architecture.aggregate.RegraViolada;

import java.util.HashMap;
import java.util.Map;

/**
 * Candidato A: o show inteiro é um agregado só. Todas as regras são conferidas na mesma transação,
 * e por isso estão sempre certas; o preço é que toda compra do show disputa a mesma versão.
 */
public final class Show {

    public static final int MAXIMO_POR_CPF = 4;

    private final Map<String, Integer> capacidade;
    private final int cotaDeMeia;
    private final Map<String, Integer> vendidos = new HashMap<>();
    private final Map<String, Integer> porCpf = new HashMap<>();
    private int meias;

    public Show(Map<String, Integer> capacidade, int cotaDeMeia) {
        this.capacidade = Map.copyOf(capacidade);
        this.cotaDeMeia = cotaDeMeia;
    }

    // <region show>
    public void comprar(Compra c) {
        if (vendidos.getOrDefault(c.setor(), 0) + c.qtd() > capacidade.get(c.setor()))
            throw new RegraViolada("R1", "setor " + c.setor() + " sem lugar para " + c.qtd());
        if (porCpf.getOrDefault(c.cpf(), 0) + c.qtd() > MAXIMO_POR_CPF)
            throw new RegraViolada("R2", c.cpf() + " passaria de " + MAXIMO_POR_CPF + " ingressos");
        if (meias + c.meias() > cotaDeMeia)
            throw new RegraViolada("R3", "cota de meia-entrada esgotada");
        vendidos.merge(c.setor(), c.qtd(), Integer::sum);
        porCpf.merge(c.cpf(), c.qtd(), Integer::sum);
        meias += c.meias();
    }
    // </region>

    public int vendidos(String setor) {
        return vendidos.getOrDefault(setor, 0);
    }

    public Show copia() {
        Show s = new Show(capacidade, cotaDeMeia);
        s.vendidos.putAll(vendidos);
        s.porCpf.putAll(porCpf);
        s.meias = meias;
        return s;
    }
}
