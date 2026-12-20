package softwarearchitecture;

import softwarearchitecture.architecture.aggregate.AggregateDemo;
import softwarearchitecture.architecture.clean.CleanArchitectureDemo;
import softwarearchitecture.architecture.contexts.ContextsDemo;
import softwarearchitecture.architecture.fitness.FitnessFunctionsDemo;
import softwarearchitecture.architecture.modular.ModularMonolithDemo;
import softwarearchitecture.architecture.strangler.StranglerFigDemo;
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
            new Example("02", "aggregate", "DDD tático: agregados", "architecture/02-aggregate.html", AggregateDemo::main),
            new Example("03", "bounded-contexts", "DDD estratégico: contextos e ACL", "architecture/03-bounded-contexts.html", ContextsDemo::main),
            new Example("04", "modular-monolith", "Monolito modular", "architecture/04-modular-monolith.html", ModularMonolithDemo::main),
            new Example("05", "strangler-fig", "Strangler Fig", "architecture/05-strangler-fig.html", StranglerFigDemo::main),
            new Example("06", "fitness-functions", "Fitness functions", "architecture/06-fitness-functions.html", FitnessFunctionsDemo::main),
            new Example("07", "test-doubles", "Test doubles", "testing/07-test-doubles.html", TestDoublesDemo::main),
            new Example("08", "property-based", "Property-based testing", "testing/08-property-based.html", PropertyBasedDemo::main),
            new Example("09", "mutation-testing", "Mutation testing", "testing/09-mutation-testing.html", MutationTestingDemo::main),
            new Example("10", "contract-testing", "Consumer-driven contract testing", "testing/10-contract-testing.html", ContractTestingDemo::main));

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
