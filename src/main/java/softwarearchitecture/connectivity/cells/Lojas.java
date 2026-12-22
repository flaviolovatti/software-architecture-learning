package softwarearchitecture.connectivity.cells;

import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * As 40 lojas que usam a plataforma, e o placar do ponto de vista delas.
 *
 * Cada loja pede, por segundo, 1,5 transferência pelo Aurora, 1 pelo Boreal e 0,75 pelo Cerrado: metade da
 * capacidade de cada banco. As chegadas são sorteadas pela semente antes de a simulação começar, para que o antes e
 * o depois recebam exatamente os mesmos pedidos. Uma loja espera 30 s; depois disso, desiste e repete uma vez.
 * Os últimos 90 s não têm chegadas novas, para que todo pedido termine dentro da janela.
 */
public final class Lojas implements Clientes {

    public static final int PRAZO = 30;
    public static final int QUANTAS = 40;
    private static final int SEM_CHEGADAS_NO_FIM = 90;
    private static final Map<String, Double> POR_SEGUNDO = Map.of("Aurora", 1.5, "Boreal", 1.0, "Cerrado", 0.75);

    /** Uma loja que, de {@code desde} até {@code ate}, pede {@code porSegundo} a mais por um banco. */
    public record Pico(String loja, String banco, long desde, long ate, double porSegundo) {
    }

    private final List<String> nomes = new ArrayList<>();
    private final List<List<Pedido>> agenda = new ArrayList<>();
    private final List<Pedido> repeticoes = new ArrayList<>();
    private final Map<Long, Pedido> abertos = new LinkedHashMap<>();
    private final Map<String, int[]> porLoja = new LinkedHashMap<>();     // transferências, falhas
    private final Map<String, int[]> porBanco = new LinkedHashMap<>();    // transferências, falhas
    private final List<Integer> desistenciasPorSegundo = new ArrayList<>();
    private long proximoId;
    private int tarde;

    public static Lojas gerar(SimuladorDeBancos sim, int segundos, List<Pico> picos) {
        return new Lojas(sim, segundos, picos);
    }

    private Lojas(SimuladorDeBancos sim, int segundos, List<Pico> picos) {
        for (int i = 1; i <= QUANTAS; i++) {
            String nome = String.format("loja-%02d", i);
            nomes.add(nome);
            porLoja.put(nome, new int[2]);
        }
        Chamadas.BANCOS.forEach(b -> porBanco.put(b, new int[2]));
        for (long t = 0; t < segundos; t++) {
            List<Pedido> chegam = new ArrayList<>();
            for (String loja : nomes) {
                for (String banco : Chamadas.BANCOS) {
                    double taxa = POR_SEGUNDO.get(banco);
                    for (Pico p : picos) {
                        if (p.loja().equals(loja) && p.banco().equals(banco) && t >= p.desde() && t < p.ate()) {
                            taxa += p.porSegundo();
                        }
                    }
                    int quantos = t >= segundos - SEM_CHEGADAS_NO_FIM ? 0 : (int) taxa + (sim.sortear(taxa - (int) taxa) ? 1 : 0);
                    for (int k = 0; k < quantos; k++) {
                        chegam.add(new Pedido(proximoId++, loja, banco, t, false));
                        porLoja.get(loja)[0]++;
                        porBanco.get(banco)[0]++;
                    }
                }
            }
            agenda.add(chegam);
            desistenciasPorSegundo.add(0);
        }
    }

    @Override
    public List<String> nomes() {
        return List.copyOf(nomes);
    }

    public long duracao() {
        return agenda.size();
    }

    /** Os pedidos novos deste segundo, e as repetições de quem desistiu no segundo anterior. */
    List<Pedido> chegando(long agora) {
        List<Pedido> chegam = new ArrayList<>(repeticoes);
        repeticoes.clear();
        chegam.addAll(agenda.get((int) agora));
        chegam.forEach(p -> abertos.put(p.id(), p));
        return chegam;
    }

    /** A plataforma concluiu. Se a loja já tinha desistido, é trabalho jogado fora. */
    @Override
    public void concluido(Pedido p, long agora) {
        if (abertos.remove(p.id()) == null) {
            tarde++;
        }
    }

    /** A plataforma desistiu e avisou a loja, que repete uma vez. */
    @Override
    public void falhou(Pedido p, long agora) {
        if (abertos.remove(p.id()) != null) {
            desistir(p, agora);
        }
    }

    /** As lojas desistem de quem passou do prazo. Os abertos entram em ordem de chegada, então o prazo também está em ordem. */
    void vencer(long agora) {
        for (Iterator<Pedido> it = abertos.values().iterator(); it.hasNext(); ) {
            Pedido p = it.next();
            if (p.prazo() > agora) {
                break;
            }
            it.remove();
            desistir(p, agora);
        }
    }

    private void desistir(Pedido p, long agora) {
        desistenciasPorSegundo.set((int) agora, desistenciasPorSegundo.get((int) agora) + 1);
        if (p.repeticao()) {
            porLoja.get(p.loja())[1]++;
            porBanco.get(p.banco())[1]++;
        } else {
            repeticoes.add(new Pedido(proximoId++, p.loja(), p.banco(), agora + 1, true));
        }
    }

    public int transferencias(String banco) {
        return porBanco.get(banco)[0];
    }

    /** Transferências que falharam duas vezes: a loja desistiu de vez. */
    public int falhas(String banco) {
        return porBanco.get(banco)[1];
    }

    public int transferencias() {
        return porBanco.values().stream().mapToInt(c -> c[0]).sum();
    }

    public int falhas() {
        return porBanco.values().stream().mapToInt(c -> c[1]).sum();
    }

    /** Lojas que perderam mais de 1% das transferências. */
    public int lojasAfetadas() {
        return (int) porLoja.values().stream().filter(c -> c[1] * 100 > c[0]).count();
    }

    /** Quantas vezes, em cada segundo, uma loja desistiu de um pedido (por prazo ou por aviso da plataforma). */
    public List<Integer> desistenciasPorSegundo() {
        return List.copyOf(desistenciasPorSegundo);
    }

    public int tarde() {
        return tarde;
    }

    public int emAberto() {
        return abertos.size() + repeticoes.size();
    }
}
