package softwarearchitecture.testing.load.after;

import softwarearchitecture.connectivity.cells.Chamadas;
import softwarearchitecture.connectivity.cells.Pedido;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.testing.load.Gerador;
import softwarearchitecture.testing.load.Medidas;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongToDoubleFunction;

/**
 * Depois: o modelo aberto. Os pedidos chegam na taxa do roteiro, responda a plataforma ou não, como chegam os
 * clientes de verdade. A latência conta do momento em que o pedido chegou. E os clientes se comportam como os do
 * exemplo 17: esperam 30 s, desistem e, se o teste mandar, repetem uma vez.
 *
 * A carga é dada em porcentagem da capacidade dos bancos (100% = Aurora 120, Boreal 80 e Cerrado 60 por segundo),
 * repartida entre as 40 lojas. As chegadas são sorteadas pela semente antes de o teste começar, para que duas
 * plataformas recebam exatamente os mesmos pedidos.
 */
public final class ChegadasAbertas implements Gerador {

    private static final Map<String, Double> CAPACIDADE_POR_LOJA = Map.of("Aurora", 3.0, "Boreal", 2.0, "Cerrado", 1.5);
    private static final int PRAZO = 30;

    private final List<String> nomes = new ArrayList<>();
    private final List<List<Pedido>> agenda = new ArrayList<>();
    private final List<Pedido> repeticoes = new ArrayList<>();
    private final Map<Long, Pedido> abertos = new LinkedHashMap<>();
    private final boolean repete;
    private final Medidas medidas;
    private long proximoId;

    // <region aberto>
    public ChegadasAbertas(SimuladorDeBancos sim, int segundos, LongToDoubleFunction porcentagem, boolean repete) {
        this.repete = repete;
        this.medidas = new Medidas(segundos);
        for (int i = 1; i <= 40; i++) {
            nomes.add(String.format("loja-%02d", i));
        }
        for (long t = 0; t < segundos; t++) {                  // a taxa não depende de como a plataforma vai
            List<Pedido> chegam = new ArrayList<>();
            double fator = porcentagem.applyAsDouble(t) / 100;
            for (String loja : nomes) {
                for (String banco : Chamadas.BANCOS) {
                    double taxa = CAPACIDADE_POR_LOJA.get(banco) * fator;
                    int n = (int) taxa + (sim.sortear(taxa - (int) taxa) ? 1 : 0);
                    for (int k = 0; k < n; k++) {
                        chegam.add(new Pedido(proximoId++, loja, banco, t, false));
                    }
                }
            }
            agenda.add(chegam);
        }
    }

    @Override
    public List<Pedido> chegando(long agora) {
        List<Pedido> chegam = new ArrayList<>(repeticoes);
        repeticoes.clear();
        chegam.addAll(agenda.get((int) agora));
        for (Pedido p : chegam) {
            abertos.put(p.id(), p);
            medidas.enviado(agora);
        }
        return chegam;
    }

    @Override
    public void concluido(Pedido p, long agora) {
        if (abertos.remove(p.id()) != null) {
            medidas.concluido(agora, (int) (agora - p.chegouEm()));      // desde a chegada: inclui a fila
        }
    }

    @Override
    public void vencer(long agora) {
        for (Iterator<Pedido> it = abertos.values().iterator(); it.hasNext(); ) {
            Pedido p = it.next();
            if (p.chegouEm() + PRAZO > agora) {
                break;
            }
            it.remove();
            desistir(p, agora);
        }
    }

    private void desistir(Pedido p, long agora) {
        if (repete && !p.repeticao()) {
            repeticoes.add(new Pedido(proximoId++, p.loja(), p.banco(), agora + 1, true));   // o cliente tenta de novo
        } else {
            medidas.perdido(agora);
        }
    }
    // </region>

    @Override
    public void falhou(Pedido p, long agora) {
        if (abertos.remove(p.id()) != null) {
            desistir(p, agora);
        }
    }

    @Override
    public List<String> nomes() {
        return List.copyOf(nomes);
    }

    @Override
    public Medidas medidas() {
        return medidas;
    }
}
