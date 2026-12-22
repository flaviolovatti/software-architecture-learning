package softwarearchitecture.testing.simulation;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.testing.simulation.after.Resultado;
import softwarearchitecture.testing.simulation.after.Simulacao;
import softwarearchitecture.testing.simulation.before.TestesDeExemplo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Qualidade e testes: deterministic simulation testing.
 * O alvo é o serviço de transferências do exemplo 12, rodando sobre o simulador de bancos da trilha de
 * conectividade, e uma cópia dele com uma linha a menos. Testes de exemplo passam nas duas. A simulação, com a
 * semente decidindo carga, tempo e falhas, acha a semente que quebra a cópia, reproduz a execução inteira e vira
 * um teste de exemplo novo.
 */
public final class SimulacaoDemo {

    private static final Function<SimuladorDeBancos, Transferencias> EXEMPLO_12 = Exemplo12::new;
    private static final Function<SimuladorDeBancos, Transferencias> REGRESSAO = ComRegressao::new;
    private static final int SEMENTES = 1_000;

    public static void main(String[] args) {
        cenario1TestesDeExemplo();
        long semente = cenarios2e3Simulacao();
        cenario4Reproduzir(semente);
        cenario5InjecaoDeFalhas();
        cenario6Determinismo();
    }

    private static void cenario1TestesDeExemplo() {
        Console.title("1. Testes de exemplo: passam no exemplo 12 e na versão com a linha a menos");
        Map<String, Boolean> a = TestesDeExemplo.rodar(EXEMPLO_12);
        Map<String, Boolean> b = TestesDeExemplo.rodar(REGRESSAO);
        Console.say("%-52s %11s %11s", "", "exemplo 12", "regressão");
        a.forEach((nome, ok) -> Console.say("%-52s %11s %11s", nome, ok ? "✓" : "✗", b.get(nome) ? "✓" : "✗"));
    }

    private static long cenarios2e3Simulacao() {
        Console.title("2. A simulação contra o exemplo 12: " + milhar(SEMENTES) + " sementes");
        List<Resultado> doze = rodar(EXEMPLO_12);
        Console.say("transferências simuladas: %s · sem resposta do banco: %s · repetições do cliente, jobs e relógio sorteados",
                milhar(doze.stream().mapToInt(Resultado::transferencias).sum()), milhar(doze.stream().mapToInt(Resultado::semResposta).sum()));
        Console.say("sementes que quebraram alguma invariante: %d", doze.stream().filter(r -> !r.passou()).count());

        Console.title("3. A mesma simulação contra a regressão");
        List<Resultado> reg = rodar(REGRESSAO);
        List<Resultado> falhas = reg.stream().filter(r -> !r.passou()).toList();
        Resultado primeira = falhas.get(0);
        Console.say("sementes que quebraram: %d de %s; a primeira foi a %d (chance de perder cada envio: %.0f%%)",
                falhas.size(), milhar(SEMENTES), primeira.semente(), primeira.chanceDeFalha() * 100);
        Console.say("invariante: %s", primeira.violacao());
        System.out.println();
        Console.say("a história de %s no rastro da semente %d:", primeira.culpada(), primeira.semente());
        primeira.rastro().de(primeira.culpada()).forEach(l -> Console.say("  %s", l));
        return primeira.semente();
    }

    private static void cenario4Reproduzir(long semente) {
        Console.title("4. A semente reproduz tudo, e vira teste");
        Resultado a = new Simulacao(REGRESSAO).rodar(semente);
        Resultado b = new Simulacao(REGRESSAO).rodar(semente);
        Console.say("semente %d, duas vezes: %d e %d linhas de rastro, impressões %s e %s → %s",
                semente, a.rastro().linhas().size(), b.rastro().linhas().size(), a.rastro().impressao(), b.rastro().impressao(),
                a.rastro().linhas().equals(b.rastro().linhas()) ? "idênticas" : "diferentes");
        Resultado c = new Simulacao(EXEMPLO_12).rodar(semente);
        Console.say("a mesma semente no exemplo 12: %s", c.passou() ? "passa" : "quebra: " + c.violacao());
        Console.say("o teste escrito a partir do rastro (perde o pedido, o reenvio perde a resposta, consulta 5 s depois):");
        Console.say("  exemplo 12: %s · regressão: %s", TestesDeExemplo.aSementeVirouTeste(EXEMPLO_12) ? "✓" : "✗",
                TestesDeExemplo.aSementeVirouTeste(REGRESSAO) ? "✓" : "✗");
    }

    private static void cenario5InjecaoDeFalhas() {
        Console.title("5. Quanto falhar: a chance de perder cada envio decide se o defeito aparece");
        Console.say("%-28s %24s", "chance de perder um envio", "sementes que acham (de 500)");
        for (double chance : new double[] {0.01, 0.05, 0.2, 0.5}) {
            Simulacao s = new Simulacao(REGRESSAO);
            long achou = 0;
            for (long semente = 1; semente <= 500; semente++) {
                achou += s.rodar(semente, chance).passou() ? 0 : 1;
            }
            Console.say("%-28s %24d", String.format(Locale.ROOT, "%.0f%%", chance * 100), achou);
        }
        Console.say("na produção, 1%% de perda é muito; na simulação, é pouco para achar um defeito que precisa de duas perdas seguidas");
    }

    private static void cenario6Determinismo() {
        Console.title("6. O que quebra o determinismo");
        Simulacao s = new Simulacao(EXEMPLO_12);
        int iguais = 0;
        for (long semente = 1; semente <= 200; semente++) {
            iguais += s.rodar(semente).rastro().linhas().equals(s.rodar(semente).rastro().linhas()) ? 1 : 0;
        }
        Console.say("200 sementes, cada uma rodada duas vezes: %d rastros idênticos", iguais);
        Console.say("o simulador e o exemplo 12 não leem o relógio do sistema, não usam threads e só sorteiam com a semente");
        System.out.println();
        Console.say("um contraexemplo: um HashSet de objetos sem hashCode próprio, percorrido duas vezes com os mesmos dados");
        Console.say("a ordem foi a mesma nas duas vezes? %s", ordemDeUmHashSet().equals(ordemDeUmHashSet()) ? "sim" : "não");
        Console.say("o hash de identidade muda a cada execução: uma decisão tomada nessa ordem não se reproduz pela semente");
    }

    /** Um objeto sem equals e hashCode: o HashSet usa a identidade, que muda a cada vez. */
    private static final class Tarefa {
        private final String nome;

        Tarefa(String nome) {
            this.nome = nome;
        }
    }

    private static List<String> ordemDeUmHashSet() {
        Set<Tarefa> tarefas = new HashSet<>();
        for (int i = 1; i <= 20; i++) {
            tarefas.add(new Tarefa("TRF-" + i));
        }
        List<String> ordem = new ArrayList<>();
        tarefas.forEach(t -> ordem.add(t.nome));
        return ordem;
    }

    private static List<Resultado> rodar(Function<SimuladorDeBancos, Transferencias> fabrica) {
        Simulacao s = new Simulacao(fabrica);
        List<Resultado> r = new ArrayList<>();
        for (long semente = 1; semente <= SEMENTES; semente++) {
            r.add(s.rodar(semente));
        }
        return r;
    }

    private static String milhar(long n) {
        return String.format(Locale.forLanguageTag("pt-BR"), "%,d", n);
    }
}
