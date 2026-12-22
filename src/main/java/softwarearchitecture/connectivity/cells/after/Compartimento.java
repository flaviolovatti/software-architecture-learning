package softwarearchitecture.connectivity.cells.after;

import softwarearchitecture.connectivity.cells.Clientes;
import softwarearchitecture.connectivity.cells.Pedido;
import softwarearchitecture.connectivity.cells.Tentativa;
import softwarearchitecture.connectivity.cells.Versao;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * Um banco dentro de uma célula: trabalhadores só dele (bulkhead), um disjuntor e um orçamento de repetições.
 * Um banco lento só prende os trabalhadores do próprio banco. Como cada chamada leva pelo menos 1 s, o número de
 * trabalhadores é também o teto de chamadas por segundo: é a parte da célula na capacidade combinada com o banco.
 */
final class Compartimento {

    private static final int REPETICOES = 3;

    private final String banco;
    private final int trabalhadores;
    private final SimuladorDeBancos sim;
    private final Clientes lojas;
    private final Janela tentativas;
    private final Disjuntor disjuntor = new Disjuntor();
    private final OrcamentoDeRetry orcamento = new OrcamentoDeRetry();
    private final Deque<Tentativa> fila = new ArrayDeque<>();
    private final List<Tentativa> esperando = new ArrayList<>();
    private final List<Tentativa> emVoo = new ArrayList<>();

    Compartimento(String banco, int trabalhadores, SimuladorDeBancos sim, Clientes lojas, Janela tentativas) {
        this.banco = banco;
        this.trabalhadores = trabalhadores;
        this.sim = sim;
        this.lojas = lojas;
        this.tentativas = tentativas;
    }

    void receber(Pedido pedido) {
        fila.addLast(new Tentativa(pedido));
        orcamento.primeiraTentativa();
    }

    // <region compartimento>
    /** O que terminou: concluir, repetir com espera e orçamento, ou desistir e avisar a loja. */
    void colher(long agora) {
        for (Iterator<Tentativa> it = emVoo.iterator(); it.hasNext(); ) {
            Tentativa t = it.next();
            if (t.terminaEm() > agora) {
                continue;
            }
            it.remove();
            tentativas.registrar(agora, t.erroNosso());
            if (t.erroNosso()) {
                lojas.falhou(t.pedido(), agora);            // repetir não conserta, e o banco não tem culpa
                continue;
            }
            disjuntor.resultado(t.atendida(), agora);
            if (t.atendida()) {
                lojas.concluido(t.pedido(), agora);
            } else if (t.repeticoes() < REPETICOES && orcamento.gastar()) {
                long espera = 1L << (t.repeticoes() + 1);   // 2, 4, 8 s, mais um sorteio de até o mesmo tanto
                t.repetir(agora + espera + sim.sortearAte(espera));
                esperando.add(t);
            } else {
                lojas.falhou(t.pedido(), agora);
            }
        }
        List<Tentativa> prontas = esperando.stream().filter(t -> t.liberadaEm() <= agora)
                .sorted(Comparator.comparingLong((Tentativa t) -> t.pedido().chegouEm()).reversed()).toList();
        esperando.removeAll(prontas);
        prontas.forEach(fila::addFirst);
    }

    /** Quem vai ao banco neste segundo: só quem a loja ainda espera, com trabalhador livre e o disjuntor deixando. */
    List<Tentativa> escolher(long agora, Versao versao, List<Tentativa> chamadas) {
        fila.removeIf(t -> t.pedido().prazo() <= agora);    // a loja já desistiu: não trabalhar para ninguém
        int vagas = Math.min(trabalhadores - emVoo.size(), disjuntor.permite(agora));
        int enviadas = 0;
        while (vagas-- > 0 && !fila.isEmpty()) {
            Tentativa t = fila.poll();
            emVoo.add(t);
            if (versao.quebra(banco)) {
                t.recusadaAqui(agora);
            } else {
                chamadas.add(t);
                enviadas++;
            }
        }
        disjuntor.enviadas(enviadas);
        return chamadas;
    }
    // </region>

    String banco() {
        return banco;
    }

    int aberturasDoDisjuntor() {
        return disjuntor.aberturas();
    }

    int repeticoesNegadas() {
        return orcamento.negadas();
    }
}
