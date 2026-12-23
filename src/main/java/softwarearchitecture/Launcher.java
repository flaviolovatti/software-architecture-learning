package softwarearchitecture;

import softwarearchitecture.architecture.aggregate.AggregateDemo;
import softwarearchitecture.architecture.branchbyabstraction.BranchByAbstractionDemo;
import softwarearchitecture.architecture.parallelrun.ParallelRunDemo;
import softwarearchitecture.testing.characterization.CaracterizacaoDemo;
import softwarearchitecture.testing.approval.AprovacaoDemo;
import softwarearchitecture.testing.fuzzing.FuzzingDemo;
import softwarearchitecture.architecture.adr.AdrDemo;
import softwarearchitecture.architecture.c4.C4Demo;
import softwarearchitecture.architecture.utilitytree.UtilityTreeDemo;
import softwarearchitecture.architecture.eventstorming.EventStormingDemo;
import softwarearchitecture.architecture.evolutionary.EvolutionaryDemo;
import softwarearchitecture.architecture.clean.CleanArchitectureDemo;
import softwarearchitecture.architecture.contexts.ContextsDemo;
import softwarearchitecture.architecture.events.EventosDemo;
import softwarearchitecture.architecture.fitness.FitnessFunctionsDemo;
import softwarearchitecture.architecture.modular.ModularMonolithDemo;
import softwarearchitecture.architecture.slices.FatiasDemo;
import softwarearchitecture.architecture.strangler.StranglerFigDemo;
import softwarearchitecture.connectivity.idempotency.IdempotenciaDemo;
import softwarearchitecture.connectivity.statemachine.MaquinaDeEstadosDemo;
import softwarearchitecture.connectivity.cells.CelulasDemo;
import softwarearchitecture.connectivity.consent.ConsentimentoDemo;
import softwarearchitecture.connectivity.reconciliation.ConciliacaoDemo;
import softwarearchitecture.connectivity.returnfiles.ArquivosDeRetornoDemo;
import softwarearchitecture.connectivity.webhooks.WebhooksDemo;
import softwarearchitecture.testing.load.CargaDemo;
import softwarearchitecture.testing.simulation.SimulacaoDemo;
import softwarearchitecture.testing.contract.ContractTestingDemo;
import softwarearchitecture.testing.doubles.TestDoublesDemo;
import softwarearchitecture.testing.mutation.MutationTestingDemo;
import softwarearchitecture.testing.property.PropertyBasedDemo;

import java.util.List;
import java.util.Optional;

/**
 * Ponto de entrada único para todos os exemplos.
 *
 * <pre>
 *   Launcher                    lista os exemplos
 *   Launcher 3                  roda o exemplo pelo número
 *   Launcher clean-architecture roda o exemplo pelo id
 * </pre>
 *
 * Cada demo continua tendo o seu próprio {@code main} e pode ser rodada direto pela IDE.
 * Para adicionar um exemplo novo: crie o pacote com a classe {@code XxxDemo} e registre uma linha em {@link #EXAMPLES}.
 */
public final class Launcher {

    @FunctionalInterface
    interface Demo {
        void run(String[] args) throws Exception;
    }

    record Example(String number, String id, String title, String doc, Demo demo) {
    }

    static final List<Example> EXAMPLES = List.of(
            new Example("01", "clean-architecture", "Clean Architecture", "architecture/01-clean-architecture.html", CleanArchitectureDemo::main),
            new Example("02", "aggregate", "DDD tático: fronteira do agregado", "architecture/02-aggregate.html", AggregateDemo::main),
            new Example("03", "bounded-contexts", "DDD estratégico: contextos e ACL", "architecture/03-bounded-contexts.html", ContextsDemo::main),
            new Example("04", "modular-monolith", "Monolito modular", "architecture/04-modular-monolith.html", ModularMonolithDemo::main),
            new Example("05", "strangler-fig", "Strangler Fig", "architecture/05-strangler-fig.html", StranglerFigDemo::main),
            new Example("06", "fitness-functions", "Fitness functions", "architecture/06-fitness-functions.html", FitnessFunctionsDemo::main),
            new Example("07", "test-doubles", "Test doubles", "testing/07-test-doubles.html", TestDoublesDemo::main),
            new Example("08", "property-based", "Property-based testing", "testing/08-property-based.html", PropertyBasedDemo::main),
            new Example("09", "mutation-testing", "Mutation testing", "testing/09-mutation-testing.html", MutationTestingDemo::main),
            new Example("10", "contract-testing", "Consumer-driven contract testing", "testing/10-contract-testing.html", ContractTestingDemo::main),
            new Example("11", "state-machine", "Máquina de estados e ACL de status por banco", "connectivity/11-state-machine.html", MaquinaDeEstadosDemo::main),
            new Example("12", "idempotency", "Idempotência e resultado desconhecido", "connectivity/12-idempotency.html", IdempotenciaDemo::main),
            new Example("13", "webhooks", "Webhooks confiáveis: entrada e saída", "connectivity/13-webhooks.html", WebhooksDemo::main),
            new Example("14", "return-files", "Ingestão idempotente de arquivos de retorno", "connectivity/14-return-files.html", ArquivosDeRetornoDemo::main),
            new Example("15", "reconciliation", "Reconciliação, liquidação D+1 e livro pendente × efetivado", "connectivity/15-reconciliation.html", ConciliacaoDemo::main),
            new Example("16", "consent", "Gestão de consentimento (Open Finance)", "connectivity/16-consent.html", ConsentimentoDemo::main),
            new Example("17", "cells", "Cell-based architecture com hot connector e retry storm", "connectivity/17-cells.html", CelulasDemo::main),
            new Example("18", "simulation-testing", "Deterministic simulation testing", "testing/18-deterministic-simulation.html", SimulacaoDemo::main),
            new Example("19", "load-testing", "Load testing", "testing/19-load-testing.html", CargaDemo::main),
            new Example("20", "event-driven", "Arquitetura orientada a eventos: coreografia e orquestração", "architecture/20-event-driven.html", EventosDemo::main),
            new Example("21", "vertical-slices", "Vertical Slice Architecture", "architecture/21-vertical-slices.html", FatiasDemo::main),
            new Example("22", "branch-by-abstraction", "Branch by Abstraction: trocar um cálculo sem branch longo", "architecture/22-branch-by-abstraction.html", BranchByAbstractionDemo::main),
            new Example("23", "parallel-run", "Parallel run: o motor novo calcula ao lado do legado até o corte", "architecture/23-parallel-run.html", ParallelRunDemo::main),
            new Example("24", "characterization", "Characterization tests: gravar o comportamento antes de refatorar", "testing/24-characterization.html", CaracterizacaoDemo::main),
            new Example("25", "approval-testing", "Approval testing: o texto aprovado por uma pessoa e o diff", "testing/25-approval-testing.html", AprovacaoDemo::main),
            new Example("26", "fuzzing", "Fuzzing: mutação guiada pela cobertura e a entrada mínima", "testing/26-fuzzing.html", FuzzingDemo::main),
            new Example("27", "adr", "Architecture Decision Records com governança checada", "architecture/27-adr.html", AdrDemo::main),
            new Example("28", "c4", "Modelo C4 verificado contra o código", "architecture/28-c4.html", C4Demo::main),
            new Example("29", "utility-tree", "Utility tree e ATAM: cenários, pesos e pontos de sensibilidade", "architecture/29-utility-tree.html", UtilityTreeDemo::main),
            new Example("30", "event-storming", "Event storming: pontos quentes e contextos sugeridos", "architecture/30-event-storming.html", EventStormingDemo::main),
            new Example("31", "evolutionary", "Arquitetura evolutiva: métricas de acoplamento por release", "architecture/31-evolutionary.html", EvolutionaryDemo::main));

    private Launcher() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            list();
            return;
        }
        String key = args[0];
        Optional<Example> found = EXAMPLES.stream()
                .filter(e -> e.id().equalsIgnoreCase(key) || e.number().equals(key) || e.number().equals("0" + key))
                .findFirst();
        if (found.isEmpty()) {
            System.err.println("Exemplo não encontrado: " + key);
            list();
            System.exit(1);
            return;
        }
        found.get().demo().run(new String[0]);
    }

    private static void list() {
        System.out.println("Exemplos disponíveis (rode com o número ou o id):");
        System.out.println();
        for (Example e : EXAMPLES) {
            System.out.printf("  %s  %-24s %s%n", e.number(), e.id(), "docs/" + e.doc());
        }
        System.out.println();
        System.out.println("  ./mvnw -q compile exec:java -Dexec.args=<número|id>");
    }
}
