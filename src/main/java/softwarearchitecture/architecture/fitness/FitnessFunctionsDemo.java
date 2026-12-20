package softwarearchitecture.architecture.fitness;

import softwarearchitecture.architecture.fitness.after.Classe;
import softwarearchitecture.architecture.fitness.after.Esteira;
import softwarearchitecture.architecture.fitness.after.FitnessFunction;
import softwarearchitecture.architecture.fitness.after.Regras;
import softwarearchitecture.architecture.fitness.after.Snapshot;
import softwarearchitecture.architecture.fitness.before.RevisaoManual;
import softwarearchitecture.common.Console;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Fitness functions: regras de arquitetura executáveis.
 * Cenário: um pull request que quebra quatro regras de uma vez. Quatro cenários: a revisão manual, a esteira,
 * a catraca para o legado e uma regra nova escrita em três linhas.
 */
public final class FitnessFunctionsDemo {

    private static final Map<String, Integer> CAMADAS = Map.of("dominio", 0, "aplicacao", 1, "infra", 2);
    private static final Set<String> API_V1 = Set.of("reservar(String)", "cancelar(String)", "listar()");

    private static Snapshot base() {
        return new Snapshot(List.of(
                new Classe("Reserva", "dominio", 120, Set.of()),
                new Classe("Repositorio", "aplicacao", 40, Set.of("Reserva")),
                new Classe("ReservarSala", "aplicacao", 90, Set.of("Reserva", "Repositorio")),
                new Classe("RepoSql", "infra", 210, Set.of("Reserva", "Repositorio"))),
                API_V1, List.of(80.0, 95.0, 110.0, 120.0, 130.0, 140.0, 150.0, 160.0, 170.0, 180.0));
    }

    /** O pull request: chega com uma quebra de cada regra, e o diff só mostra bem uma delas. */
    private static Snapshot pullRequest() {
        return new Snapshot(List.of(
                new Classe("Reserva", "dominio", 120, Set.of("RepoSql")),                        // domínio usa infra
                new Classe("Repositorio", "aplicacao", 40, Set.of("Reserva")),
                new Classe("ReservarSala", "aplicacao", 780, Set.of("Reserva", "Repositorio")),  // 780 linhas
                new Classe("RepoSql", "infra", 210, Set.of("Reserva", "Repositorio"))),
                Set.of("reservar(String, int)", "listar()"),                                     // reservar(String) e cancelar sumiram
                List.of(80.0, 95.0, 110.0, 120.0, 130.0, 140.0, 150.0, 190.0, 260.0, 340.0));    // p95 estourou
    }

    private static Esteira esteira() {
        return new Esteira()
                .regra("classes com até 500 linhas", Regras.tamanhoMaximoDeClasse(500))
                .regra("dependências só apontam para dentro", Regras.camadasRespeitadas(CAMADAS))
                .regra("o que é API pública não some sem aviso", Regras.apiCompativel(API_V1))
                .regra("p95 de latência abaixo de 200 ms", Regras.latenciaP95(200));
    }

    public static void main(String[] args) {
        cenario1RevisaoManual();
        cenario2Esteira();
        cenario3Catraca();
        cenario4NovaRegra();
    }

    private static void cenario1RevisaoManual() {
        Console.title("1. Regras no wiki: a revisão pega o que o diff mostra");
        List<String> quebradas = new ArrayList<>(esteira().executar(pullRequest()).falhas());
        List<String> pegas = RevisaoManual.oQueARevisaoPega(quebradas);
        Console.say("regras no wiki: %d (a de ciclos ainda não virou código)", RevisaoManual.REGRAS_NO_WIKI.size());
        Console.say("regras que o pull request quebra: %d", quebradas.size());
        Console.say("regras que a revisão pegou: %d → %s", pegas.size(), pegas);
        Console.say("passaram sem ninguém ver: %s", quebradas.stream().filter(r -> !pegas.contains(r)).toList());
    }

    private static void cenario2Esteira() {
        Console.title("2. As mesmas regras como código: a esteira reprova com o motivo");
        Esteira.Relatorio ok = esteira().executar(base());
        Console.say("commit base → %s", ok.passou() ? "passou nas 4 regras" : "falhou");
        Esteira.Relatorio r = esteira().executar(pullRequest());
        Console.say("pull request → %s", r.passou() ? "passou" : "REPROVADO em " + r.falhas().size() + " regras");
        r.resultados().forEach((nome, res) -> {
            Console.say("  %s %s", res.ok() ? "✓" : "✗", nome);
            res.achados().forEach(a -> Console.say("      %s", a));
        });
    }

    private static void cenario3Catraca() {
        Console.title("3. Catraca: o legado já viola a regra, mas nada novo entra e o número só desce");
        Snapshot legado = new Snapshot(List.of(
                new Classe("Faturamento", "aplicacao", 910, Set.of()),
                new Classe("Relatorio", "aplicacao", 620, Set.of()),
                new Classe("Importador", "infra", 540, Set.of())), API_V1, List.of(100.0));
        Esteira catraca = new Esteira().regraComCatraca("classes com até 500 linhas", Regras.tamanhoMaximoDeClasse(500), 3);
        Console.say("legado hoje: %d classes grandes, aceitas pela catraca → %s", 3, catraca.executar(legado).passou() ? "passa" : "falha");
        List<Classe> comNova = new ArrayList<>(legado.classes());
        comNova.add(new Classe("Nova", "aplicacao", 600, Set.of()));
        Snapshot piorou = new Snapshot(comNova, API_V1, List.of(100.0));
        Console.say("uma quarta classe grande entra → %s", catraca.executar(piorou).passou() ? "passa" : "falha, nenhuma nova é aceita");
        Esteira apertada = new Esteira().regraComCatraca("classes com até 500 linhas", Regras.tamanhoMaximoDeClasse(500), 2);
        Snapshot melhorou = new Snapshot(legado.classes().subList(0, 2), API_V1, List.of(100.0));
        Console.say("duas refatoradas, a catraca aperta para 2 → %s", apertada.executar(melhorou).passou() ? "passa e a dívida aceita cai" : "falha");
    }

    private static void cenario4NovaRegra() {
        Console.title("4. Uma regra nova custa três linhas: o domínio não usa a infraestrutura de relógio");
        FitnessFunction semRelogioNoDominio = s -> FitnessFunction.Resultado.falhou(s.classes().stream()
                .filter(c -> c.camada().equals("dominio") && c.usa().contains("RelogioDoSistema"))
                .map(c -> c.nome() + " lê o relógio direto; receba o horário como parâmetro").toList());
        Snapshot suspeito = new Snapshot(List.of(new Classe("Reserva", "dominio", 90, Set.of("RelogioDoSistema"))), API_V1, List.of(100.0));
        Console.say("base → %s", semRelogioNoDominio.avaliar(base()).ok() ? "ok" : "falhou");
        Console.say("suspeito → %s", semRelogioNoDominio.avaliar(suspeito).achados());
    }

    private FitnessFunctionsDemo() {
    }
}
