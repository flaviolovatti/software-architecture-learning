package softwarearchitecture.testing.simulation.after;

import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro.Resolucao;
import softwarearchitecture.connectivity.idempotency.after.Resposta;
import softwarearchitecture.connectivity.idempotency.after.Resposta.Situacao;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.testing.simulation.Transferencias;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Depois: um teste que não escolhe as falhas. A semente decide tudo: quantas transferências, por qual banco, de
 * quanto, quando o cliente repete a chave, quando o job de pendentes roda, quanto o relógio anda e quais respostas
 * se perdem. Depois de cada passo, e no fim, as invariantes são verificadas. Uma falha vem com a semente, e a
 * semente reproduz a execução inteira, linha por linha.
 */
public final class Simulacao {

    private static final List<String> BANCOS = List.of("Aurora", "Boreal", "Cerrado");
    private static final double[] CHANCES = {0.02, 0.05, 0.1, 0.2, 0.3, 0.5};
    private static final int PASSOS = 80;

    private final Function<SimuladorDeBancos, Transferencias> fabrica;

    public Simulacao(Function<SimuladorDeBancos, Transferencias> fabrica) {
        this.fabrica = fabrica;
    }

    /** Roda uma semente com a chance de falha sorteada por ela. */
    public Resultado rodar(long semente) {
        return rodar(semente, -1);
    }

    // <region simulacao>
    public Resultado rodar(long semente, double chanceFixa) {
        SimuladorDeBancos sim = new SimuladorDeBancos(semente);
        double chance = chanceFixa >= 0 ? chanceFixa : CHANCES[(int) sim.sortearAte(CHANCES.length - 1)];
        sim.sortearFalhas(chance);
        Transferencias api = fabrica.apply(sim);
        Rastro rastro = new Rastro(sim.relogio());
        Estado estado = new Estado(sim, api, rastro);

        for (int passo = 0; passo < PASSOS && estado.violacao == null; passo++) {
            switch ((int) sim.sortearAte(9)) {
                case 0, 1, 2, 3 -> estado.novaTransferencia();
                case 4 -> estado.clienteRepete();
                case 5, 6 -> estado.resolverPendentes();
                default -> sim.relogio().avancar(Duration.ofSeconds(1 + sim.sortearAte(39)));
            }
            estado.verificarDuranteAExecucao();
        }
        sim.sortearFalhas(0);                            // a rede se acalma: o que estava pendente tem que resolver
        for (int i = 0; i < 6 && estado.violacao == null; i++) {
            sim.relogio().avancar(Duration.ofSeconds(35));
            estado.resolverPendentes();
            estado.verificarDuranteAExecucao();
        }
        estado.verificarNoFim();
        return new Resultado(semente, chance, estado.chaves.size(), estado.semResposta, estado.violacao, estado.culpada, rastro);
    }
    // </region>

    private record Pedido(String banco, String destino, long centavos, String referencia) {
    }

    private static final class Estado {
        final SimuladorDeBancos sim;
        final Transferencias api;
        final Rastro rastro;
        final Map<String, Pedido> chaves = new LinkedHashMap<>();
        final Map<String, Situacao> visao = new LinkedHashMap<>();       // por referência: o que a plataforma acha
        int execucoesVistas;
        int semResposta;
        String violacao;
        String culpada;

        Estado(SimuladorDeBancos sim, Transferencias api, Rastro rastro) {
            this.sim = sim;
            this.api = api;
            this.rastro = rastro;
        }

        void novaTransferencia() {
            String chave = "k-" + (chaves.size() + 1);
            String banco = BANCOS.get((int) sim.sortearAte(2));
            long centavos = 100 + sim.sortearAte(99_900);
            Resposta r = api.transferir(chave, banco, "d-" + (chaves.size() + 1), centavos);
            chaves.put(chave, new Pedido(banco, "d-" + (chaves.size() + 1), centavos, r.referencia()));
            visao.put(r.referencia(), r.situacao());
            if (r.situacao() == Situacao.DESCONHECIDA) {
                semResposta++;
            }
            rastro.anotar(chave + " → " + banco + ": " + r.situacao() + " · " + r.referencia());
            anotarExecucoes();
        }

        void clienteRepete() {
            if (chaves.isEmpty()) {
                return;
            }
            List<String> usadas = new ArrayList<>(chaves.keySet());
            String chave = usadas.get((int) sim.sortearAte(usadas.size() - 1));
            Pedido p = chaves.get(chave);
            Resposta r = api.transferir(chave, p.banco(), p.destino(), p.centavos());
            rastro.anotar(chave + " repetida pelo cliente: " + r.situacao() + " · " + r.referencia());
            anotarExecucoes();
        }

        void resolverPendentes() {
            Map<String, Resolucao> res = api.resolverPendentes();
            res.forEach((ref, r) -> {
                rastro.anotar("pendentes: " + r + " · " + ref);
                if (r == Resolucao.ENCONTRADA || r == Resolucao.REENVIADA) {
                    visao.put(ref, Situacao.ACEITA);
                }
            });
            anotarExecucoes();
        }

        /** O simulador sabe o que o banco de fato executou; o rastro mostra, para quem for investigar. */
        void anotarExecucoes() {
            List<SimuladorDeBancos.Execucao> todas = sim.execucoes();
            for (int i = execucoesVistas; i < todas.size(); i++) {
                rastro.anotar("  (o " + todas.get(i).banco() + " executou " + todas.get(i).pedido().referencia() + ")");
            }
            execucoesVistas = todas.size();
        }

        // <region invariantes>
        /** Dinheiro não sai duas vezes. Verificado depois de cada passo, para apontar o momento exato. */
        void verificarDuranteAExecucao() {
            for (Pedido p : chaves.values()) {
                if (sim.execucoesDe(p.banco(), p.referencia()) > 1) {
                    falhar("o " + p.banco() + " executou " + p.referencia() + " " + sim.execucoesDe(p.banco(), p.referencia()) + " vezes", p);
                    return;
                }
            }
        }

        /** Depois que a rede se acalma: o que a plataforma diz ter feito foi feito, e onde há consulta, nada fica pendente. */
        void verificarNoFim() {
            for (Pedido p : chaves.values()) {
                if (violacao != null) {
                    return;
                }
                long execucoes = sim.execucoesDe(p.banco(), p.referencia());
                Situacao s = visao.get(p.referencia());
                if (s == Situacao.ACEITA && execucoes != 1) {
                    falhar(p.referencia() + " está ACEITA na plataforma e foi executada " + execucoes + " vezes", p);
                } else if (s != Situacao.ACEITA && sim.capacidades(p.banco()).temConsulta()) {
                    falhar(p.referencia() + " continua " + s + " no " + p.banco() + ", que tem consulta", p);
                }
            }
        }
        // </region>

        void falhar(String motivo, Pedido p) {
            violacao = motivo;
            culpada = p.referencia();
            rastro.anotar("INVARIANTE QUEBRADA: " + motivo);
        }
    }
}
