package softwarearchitecture.testing.mutation;

import softwarearchitecture.common.Console;
import softwarearchitecture.testing.mutation.after.Compilador;
import softwarearchitecture.testing.mutation.after.Mutador;
import softwarearchitecture.testing.mutation.after.Mutante;
import softwarearchitecture.testing.mutation.after.Suite;
import softwarearchitecture.testing.mutation.before.CoberturaEnganosa;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Mutation testing. Cenário: a tabela de frete. Cinco cenários: cobertura de 100% sem nenhum assert,
 * os mutantes gerados, a suíte fraca deixando mutantes sobreviverem e a suíte forte matando todos.
 * Rode a partir da raiz do projeto: o mutador lê o fonte de Frete.java.
 */
public final class MutationTestingDemo {

    public static void main(String[] args) {
        String fonte = Mutador.lerFonte();
        List<Mutante> mutantes = Mutador.gerar(fonte);
        Method original = Compilador.compilar(fonte);

        cenario1Cobertura();
        cenario2Mutantes(mutantes);
        cenario3(3, fonte, original, mutantes, Suite.fraca());
        cenario3(4, fonte, original, mutantes, Suite.forte());
        cenario5Equivalente();
    }

    private static void cenario1Cobertura() {
        Console.title("1. Cobertura de linhas: 100%, e nenhum erro seria notado");
        CoberturaEnganosa.testeQueExecutaTudo();
        Console.say("o teste passou por todas as linhas e continuaria verde com o cálculo errado.");
    }

    private static void cenario2Mutantes(List<Mutante> mutantes) {
        Console.title("2. O mutador troca um operador ou constante por vez");
        mutantes.forEach(m -> Console.say("mutante %2d  %s", m.numero(), m.descricao()));
        Console.say("%d mutantes. Cada um é uma versão do código com exatamente um defeito plantado.", mutantes.size());
    }

    private static void cenario3(int numero, String fonte, Method original, List<Mutante> mutantes, Suite suite) {
        Console.title(numero + ". Suíte " + suite.nome() + " (" + suite.tamanho() + " testes) contra os mutantes");
        String base = suite.primeiraFalha(original);
        Console.say("contra o código original: %s", base == null ? "✓ todos passam" : "✗ falha em " + base);
        int mortos = 0, sobreviventes = 0, naoCompilam = 0;
        List<Mutante> vivos = new ArrayList<>();
        for (Mutante m : mutantes) {
            Method versao = Compilador.compilar(m.codigo());
            if (versao == null) {
                naoCompilam++;
                continue;
            }
            String quem = suite.primeiraFalha(versao);
            if (quem != null) {
                mortos++;
                Console.say("morto       %2d  %-26s pego por \"%s\"", m.numero(), m.descricao(), quem);
            } else {
                sobreviventes++;
                vivos.add(m);
                Console.say("SOBREVIVEU  %2d  %-26s nenhum teste notou", m.numero(), m.descricao());
            }
        }
        int validos = mortos + sobreviventes;
        Console.say("pontuação de mutação: %d de %d = %d%% (%d não compilaram e foram descartados)",
                mortos, validos, validos == 0 ? 0 : 100 * mortos / validos, naoCompilam);
        if (!vivos.isEmpty()) {
            Console.say("o que falta testar: %s", vivos.stream().map(Mutante::descricao).toList());
        }
    }

    private static void cenario5Equivalente() {
        Console.title("5. Quando o mutante sobrevive e não há o que testar");
        Console.say("trocar `x * 1` por `x / 1` gera um mutante que se comporta igual ao original (mutante equivalente).");
        Console.say("nenhum teste consegue matá-lo. Por isso a meta realista é perto de 100%%, e não exatamente 100%%.");
    }
}
