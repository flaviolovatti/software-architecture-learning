package softwarearchitecture.connectivity.cells.before;

import softwarearchitecture.connectivity.cells.Chamadas;
import softwarearchitecture.connectivity.cells.Clientes;
import softwarearchitecture.connectivity.cells.Pedido;
import softwarearchitecture.connectivity.cells.Plataforma;
import softwarearchitecture.connectivity.cells.Tentativa;
import softwarearchitecture.connectivity.cells.Versao;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Antes: uma frota só, com 260 trabalhadores e uma fila, para todas as lojas e todos os bancos.
 * Um timeout é repetido na hora, até 3 vezes. A fila é atendida na ordem, sem olhar o banco nem o prazo.
 * Uma versão nova do conector vai para a frota inteira de uma vez.
 */
public final class PoolCompartilhado implements Plataforma {

    private final SimuladorDeBancos sim;
    private final Clientes lojas;

    public PoolCompartilhado(SimuladorDeBancos sim, Clientes lojas) {
        this.sim = sim;
        this.lojas = lojas;
    }

    // <region before>
    private static final int TRABALHADORES = 260;      // os mesmos 260 das quatro células do depois
    private static final int REPETICOES = 3;

    private final Deque<Tentativa> fila = new ArrayDeque<>();
    private final List<Tentativa> emVoo = new ArrayList<>();
    private Versao versao = Versao.V1;

    public void implantar(Versao nova) {
        versao = nova;                                  // na frota inteira, de uma vez
    }

    @Override
    public void receber(Pedido pedido) {
        fila.addLast(new Tentativa(pedido));
    }

    @Override
    public void segundo(long agora) {
        for (Iterator<Tentativa> it = emVoo.iterator(); it.hasNext(); ) {
            Tentativa t = it.next();
            if (t.terminaEm() > agora) {
                continue;
            }
            it.remove();
            if (t.atendida()) {
                lojas.concluido(t.pedido(), agora);
            } else if (t.repeticoes() < REPETICOES) {
                t.repetir(agora);                       // na hora, sem espera, seja qual for o erro
                fila.addLast(t);
            } else {
                lojas.falhou(t.pedido(), agora);
            }
        }
        Map<String, List<Tentativa>> chamadas = new LinkedHashMap<>();
        int livres = TRABALHADORES - emVoo.size();
        while (livres-- > 0 && !fila.isEmpty()) {
            Tentativa t = fila.poll();                  // quem estiver na frente: qualquer banco, mesmo vencido
            emVoo.add(t);
            if (versao.quebra(t.banco())) {
                t.recusadaAqui(agora);
            } else {
                chamadas.computeIfAbsent(t.banco(), b -> new ArrayList<>()).add(t);
            }
        }
        Chamadas.enviar(sim, chamadas, agora);
    }
    // </region>
}
