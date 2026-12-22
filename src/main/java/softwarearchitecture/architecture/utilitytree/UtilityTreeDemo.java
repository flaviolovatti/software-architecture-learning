package softwarearchitecture.architecture.utilitytree;

import softwarearchitecture.architecture.utilitytree.after.Atributo;
import softwarearchitecture.architecture.utilitytree.after.Avaliacao;
import softwarearchitecture.architecture.utilitytree.after.Candidata;
import softwarearchitecture.common.Console;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Utility tree e ATAM: transformar atributos de qualidade vagos ("rápido", "confiável") em cenários concretos,
 * priorizar por importância e dificuldade, e pontuar candidatas. O resultado mais útil é a sensibilidade aos pesos:
 * a partir de qual prioridade a escolha muda, e a discussão deixa de ser opinião. Não confundir com o ponto de
 * sensibilidade do ATAM, que é uma decisão de arquitetura que afeta a resposta de um atributo de qualidade.
 */
public final class UtilityTreeDemo {

    private static final List<Atributo> ARVORE = List.of(
            new Atributo("A1", "Desempenho", "cobrar 10 mil assinaturas em até 5 minutos", 5, 3),
            new Atributo("A2", "Disponibilidade", "falha de um banco parceiro não para as outras cobranças", 5, 4),
            new Atributo("A3", "Custo", "infraestrutura abaixo de R$ 8 mil por mês", 3, 2),
            new Atributo("A4", "Mudabilidade", "novo meio de pagamento entra em duas semanas", 4, 3));

    private static final List<Candidata> CANDIDATAS = List.of(
            new Candidata("Monolito simples", Map.of("A1", 3, "A2", 2, "A3", 5, "A4", 3)),
            new Candidata("Monolito modular com fila", Map.of("A1", 4, "A2", 4, "A3", 4, "A4", 4)),
            new Candidata("Microserviços por domínio", Map.of("A1", 4, "A2", 5, "A3", 2, "A4", 5)));

    public static void main(String[] args) {
        cenario1Arvore();
        cenario2Pontuacao();
        cenario3Sensibilidade();
        cenario4Riscos();
    }

    private static void cenario1Arvore() {
        Console.title("1. A árvore de utilidade: atributo, cenário, importância e dificuldade");
        ARVORE.forEach(a -> Console.say("%s %-14s %s · importância %d · dificuldade %d", a.id(), a.atributo(), a.cenario(), a.importancia(), a.dificuldade()));
        Console.say("'rápido' não é cenário. 'cobrar 10 mil assinaturas em até 5 minutos' é.");
    }

    private static void cenario2Pontuacao() {
        Console.title("2. Pontuação com os pesos da árvore");
        Avaliacao avaliacao = new Avaliacao(ARVORE, CANDIDATAS);
        Map<String, Integer> pesos = avaliacao.pesosDaArvore();
        CANDIDATAS.stream()
                .sorted(Comparator.comparingInt((Candidata c) -> avaliacao.pontuacao(c, pesos)).reversed())
                .forEach(c -> Console.say("%-28s pontuação %d", c.nome(), avaliacao.pontuacao(c, pesos)));
        Console.say("vencedora com os pesos atuais: %s", avaliacao.vencedora(pesos).nome());
    }

    private static void cenario3Sensibilidade() {
        Console.title("3. Sensibilidade aos pesos: com que peso a vencedora muda");
        Avaliacao avaliacao = new Avaliacao(ARVORE, CANDIDATAS);
        Map<String, Integer> pesos = avaliacao.pesosDaArvore();
        Console.say("vencedora com os pesos atuais: %s", avaliacao.vencedora(pesos).nome());
        for (Atributo a : ARVORE) {
            List<String> viradas = avaliacao.faixasDeVirada(a.id(), pesos);
            Console.say("%s %-14s peso atual %d", a.id(), a.atributo(), a.importancia());
            if (viradas.isEmpty()) Console.say("     não muda a vencedora em nenhum peso de 0 a 10");
            viradas.forEach(v -> Console.say("     %s", v));
        }
        Console.say("a discussão com o time passa a ser sobre esses pesos, não sobre a arquitetura em abstrato.");
        Console.say("isto é análise de sensibilidade da pontuação. No ATAM, ponto de sensibilidade é uma decisão de arquitetura,");
        Console.say("como a fila entre a cobrança e o banco, que muda a resposta de um atributo: aqui, a disponibilidade.");
    }

    private static void cenario4Riscos() {
        Console.title("4. Riscos e tradeoffs: onde a arquitetura precisa de mais atenção");
        ARVORE.stream().sorted(Comparator.comparingInt(Atributo::risco).reversed())
                .forEach(a -> Console.say("%s %-14s risco %2d (importância %d × dificuldade %d)", a.id(), a.atributo(), a.risco(), a.importancia(), a.dificuldade()));
        CANDIDATAS.forEach(c -> {
            int maior = ARVORE.stream().mapToInt(a -> c.notas().get(a.id())).max().orElse(0);
            int menor = ARVORE.stream().mapToInt(a -> c.notas().get(a.id())).min().orElse(0);
            String forte = ARVORE.stream().filter(a -> c.notas().get(a.id()) == maior).map(Atributo::atributo).collect(java.util.stream.Collectors.joining(", "));
            String fraca = ARVORE.stream().filter(a -> c.notas().get(a.id()) == menor).map(Atributo::atributo).collect(java.util.stream.Collectors.joining(", "));
            if (maior == menor) Console.say("%-28s notas iguais em todos os atributos: a árvore não a diferencia", c.nome());
            else Console.say("%-28s forte em %s · fraca em %s", c.nome(), forte, fraca);
        });
    }

    private UtilityTreeDemo() {
    }
}
