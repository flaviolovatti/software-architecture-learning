package softwarearchitecture.architecture.aggregate.after;

import softwarearchitecture.architecture.aggregate.Compra;

import java.util.HashMap;
import java.util.Map;

/**
 * Uma visão de leitura do show inteiro: ingressos por CPF e meias vendidas. É atualizada pelos fatos
 * de venda, depois da gravação; quem a consulta no meio de uma rodada vê o estado do começo dela.
 */
public final class Projecao {

    private final Map<String, Integer> porCpf = new HashMap<>();
    private int meias;

    public void registrar(Compra c) {
        porCpf.merge(c.cpf(), c.qtd(), Integer::sum);
        meias += c.meias();
    }

    public void desfazer(Compra c) {
        porCpf.merge(c.cpf(), -c.qtd(), Integer::sum);
        meias -= c.meias();
    }

    public int porCpf(String cpf) {
        return porCpf.getOrDefault(cpf, 0);
    }

    public int meias() {
        return meias;
    }

    public Projecao copia() {
        Projecao p = new Projecao();
        p.porCpf.putAll(porCpf);
        p.meias = meias;
        return p;
    }
}
