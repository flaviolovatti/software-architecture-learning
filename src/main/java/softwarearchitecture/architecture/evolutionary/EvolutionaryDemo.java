package softwarearchitecture.architecture.evolutionary;

import softwarearchitecture.architecture.evolutionary.after.Metricas;
import softwarearchitecture.architecture.evolutionary.after.Pacote;
import softwarearchitecture.architecture.evolutionary.after.Release;
import softwarearchitecture.common.Console;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Arquitetura evolutiva: a arquitetura muda com o tempo, e o que importa é a tendência. A contagem de atalhos de camada
 * por release mostra a deriva antes que ela vire um ciclo. Uma regra fixa barra a release que fecha o ciclo, e uma catraca
 * sobre a contagem de atalhos barra a deriva já no primeiro atalho.
 */
public final class EvolutionaryDemo {

    public static void main(String[] args) {
        List<Release> historico = historico();
        cenario1Tendencia(historico);
        cenario2FitnessFunction(historico);
        cenario3Corrigido(historico);
    }

    /** Seis releases de um sistema de pedidos: os atalhos aparecem na 1.1 e o ciclo, na 1.3. */
    private static List<Release> historico() {
        return List.of(
                new Release("1.0", List.of(
                        new Pacote("web", Set.of("aplicacao")),
                        new Pacote("aplicacao", Set.of("dominio")),
                        new Pacote("dominio", Set.of()),
                        new Pacote("infra", Set.of("dominio")))),
                new Release("1.1", List.of(
                        new Pacote("web", Set.of("aplicacao")),
                        new Pacote("aplicacao", Set.of("dominio", "infra")),   // atalho para a infra
                        new Pacote("dominio", Set.of()),
                        new Pacote("infra", Set.of("dominio")))),
                new Release("1.2", List.of(
                        new Pacote("web", Set.of("aplicacao", "infra")),
                        new Pacote("aplicacao", Set.of("dominio", "infra")),
                        new Pacote("dominio", Set.of()),
                        new Pacote("infra", Set.of("dominio")))),
                new Release("1.3", List.of(
                        new Pacote("web", Set.of("aplicacao", "infra")),
                        new Pacote("aplicacao", Set.of("dominio", "infra")),
                        new Pacote("dominio", Set.of("infra")),           // o núcleo passa a depender da infra: ciclo dominio ↔ infra
                        new Pacote("infra", Set.of("dominio")))),
                new Release("1.4", List.of(
                        new Pacote("web", Set.of("aplicacao")),
                        new Pacote("aplicacao", Set.of("dominio")),
                        new Pacote("dominio", Set.of()),
                        new Pacote("infra", Set.of("dominio")))),
                new Release("1.5", List.of(
                        new Pacote("web", Set.of("aplicacao")),
                        new Pacote("aplicacao", Set.of("dominio")),
                        new Pacote("dominio", Set.of()),
                        new Pacote("infra", Set.of("dominio")),
                        new Pacote("relatorios", Set.of("aplicacao")))));
    }

    private static void cenario1Tendencia(List<Release> historico) {
        Console.title("1. Tendência: os atalhos de camada sobem enquanto a média de instabilidade cai");
        for (Release r : historico) {
            Console.say("release %s · atalhos de camada %d · I(dominio) %s · instabilidade média %s", r.versao(),
                    Metricas.atalhosDeCamada(r).size(), fmt(Metricas.instabilidade(r).get("dominio")),
                    fmt(Metricas.instabilidadeMedia(r)));
        }
        Console.say("a média cai de 0.63 para 0.50 justamente quando os atalhos aparecem: ela esconde a deriva.");
        Console.say("a contagem de atalhos mostra a direção desde a 1.1, duas releases antes do ciclo.");
    }

    private static void cenario2FitnessFunction(List<Release> historico) {
        Console.title("2. Funções de fitness: uma regra fixa e uma catraca sobre a tendência");
        Release anterior = null;
        for (Release r : historico) {
            List<String> fixa = Metricas.violacoesDaRegraFixa(r);
            boolean catraca = Metricas.catracaPassa(anterior, r);
            int antes = anterior == null ? 0 : Metricas.atalhosDeCamada(anterior).size();
            int agora = Metricas.atalhosDeCamada(r).size();
            Console.say("release %s · regra fixa: %s · catraca: %s", r.versao(),
                    fixa.isEmpty() ? "passa" : "BARRA",
                    catraca ? "passa" : "BARRA (atalhos " + antes + " → " + agora + ")");
            fixa.forEach(x -> Console.say("  · %s", x));
            if (!catraca) {
                List<String> novos = Metricas.atalhosDeCamada(r);
                if (anterior != null) novos.removeAll(Metricas.atalhosDeCamada(anterior));
                novos.forEach(x -> Console.say("  · atalho novo: %s", x));
            }
            anterior = r;
        }
        Console.say("só com a regra fixa, a deriva passa por duas releases e é barrada apenas na 1.3, já com o ciclo.");
        Console.say("com a catraca, o primeiro atalho já não entra: a 1.1 teria sido barrada.");
    }

    private static void cenario3Corrigido(List<Release> historico) {
        Console.title("3. Depois da correção: o domínio volta a não depender de ninguém");
        Release r14 = historico.get(4);
        Console.say("release %s · atalhos %d · ciclos %d · I(dominio) %s", r14.versao(),
                Metricas.atalhosDeCamada(r14).size(), Metricas.ciclos(r14).size(),
                fmt(Metricas.instabilidade(r14).get("dominio")));
        Release r15 = historico.get(5);
        Console.say("release %s · o pacote relatorios entra e depende só de aplicacao: regra fixa %s, catraca %s",
                r15.versao(), Metricas.violacoesDaRegraFixa(r15).isEmpty() ? "passa" : "BARRA",
                Metricas.catracaPassa(r14, r15) ? "passa" : "BARRA");
        Console.say("o que a função de fitness protege não é uma arquitetura fixa, é a direção das dependências ao longo do tempo.");
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private EvolutionaryDemo() {
    }
}
