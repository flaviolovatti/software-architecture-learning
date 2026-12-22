package softwarearchitecture.connectivity.cells.after;

import softwarearchitecture.connectivity.cells.Chamadas;
import softwarearchitecture.connectivity.cells.Clientes;
import softwarearchitecture.connectivity.cells.Pedido;
import softwarearchitecture.connectivity.cells.Tentativa;
import softwarearchitecture.connectivity.cells.Versao;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Uma célula: uma cópia completa da plataforma, com as suas lojas, os seus trabalhadores e a sua versão do conector.
 * Nada é compartilhado entre células além dos bancos, e por isso cada uma recebe uma parte da capacidade de cada um:
 * com 4 células, o Aurora (120 por segundo) vira 30 trabalhadores em cada.
 */
public final class Celula {

    private final int numero;
    private final Map<String, Compartimento> compartimentos = new LinkedHashMap<>();
    private final Janela tentativas = new Janela(30);
    private Versao versao = Versao.V1;

    Celula(int numero, int celulas, SimuladorDeBancos sim, Clientes lojas) {
        this.numero = numero;
        for (String banco : Chamadas.BANCOS) {
            int parte = sim.sobCarga(banco).capacidadeNominal() / celulas;
            compartimentos.put(banco, new Compartimento(banco, parte, sim, lojas, tentativas));
        }
    }

    void receber(Pedido pedido) {
        compartimentos.get(pedido.banco()).receber(pedido);
    }

    void colher(long agora) {
        compartimentos.values().forEach(c -> c.colher(agora));
    }

    void escolher(long agora, Map<String, List<Tentativa>> chamadas) {
        for (Compartimento c : compartimentos.values()) {
            c.escolher(agora, versao, chamadas.computeIfAbsent(c.banco(), b -> new ArrayList<>()));
        }
    }

    void implantar(Versao nova) {
        versao = nova;
    }

    public int numero() {
        return numero;
    }

    public Versao versao() {
        return versao;
    }

    /** Tentativas terminadas nos últimos 30 s, e quantas foram erro nosso: o que o portão da implantação olha. */
    int tentativasRecentes(long agora) {
        return tentativas.total(agora);
    }

    int errosNossosRecentes(long agora) {
        return tentativas.marcados(agora);
    }

    public int aberturasDoDisjuntor(String banco) {
        return compartimentos.get(banco).aberturasDoDisjuntor();
    }

    public int repeticoesNegadas(String banco) {
        return compartimentos.get(banco).repeticoesNegadas();
    }
}
