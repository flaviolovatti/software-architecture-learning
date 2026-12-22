package softwarearchitecture.testing.fuzzing;

import softwarearchitecture.common.Console;
import softwarearchitecture.testing.fuzzing.after.Cobertura;
import softwarearchitecture.testing.fuzzing.after.Fuzzer;
import softwarearchitecture.testing.fuzzing.after.ParserDeLinhaCorrigido;
import softwarearchitecture.testing.fuzzing.before.ParserDeLinha;

import java.util.List;

/**
 * Fuzzing: gerar entradas por mutação e guiar a geração pela cobertura do código.
 * Um teste de exemplo raramente acerta o caso que estoura o índice no fim do texto. O fuzzer chega lá sozinho.
 */
public final class FuzzingDemo {

    private static final List<String> SEMENTES = List.of(
            "T001000000012320261222 Pagamento da fatura",
            "T002000000050020261223 Estorno parcial");

    public static void main(String[] args) {
        cenario1AleatorioPuro();
        cenario2Guiado();
        cenario3Corrigido();
    }

    private static Object parseLegado(String linha) {
        return new ParserDeLinha().parse(linha);
    }

    private static void cenario1AleatorioPuro() {
        Console.title("1. Mutação aleatória pura: cada mutação parte sempre da semente");
        Fuzzer.Relatorio r = new Fuzzer(7, FuzzingDemo::parseLegado).executar(false, SEMENTES, 50_000);
        Console.say("semente 7: %s", descrever(r));
    }

    private static void cenario2Guiado() {
        Console.title("2. Guiado pela cobertura: entradas que tocam ramos novos viram sementes");
        Fuzzer.Relatorio r = new Fuzzer(7, FuzzingDemo::parseLegado).executar(true, SEMENTES, 50_000);
        Console.say("semente 7: %s", descrever(r));
        if (r.falha() != null) {
            Console.say("entrada mínima que reproduz: \"%s\" (%d caracteres)",
                    r.falha().entrada().replace("\n", "\\n"), r.falha().entrada().length());
            Console.say("o caminho que estoura é ler a barra e depois o caractere que já não existe: ramo que a semente não tocava.");
        }
        comparar();
        Console.say("neste defeito raso, a aleatória já acha, e o guiado gasta execuções em ramos que não levam ao defeito.");
        Console.say("o feedback compensa quando o defeito fica atrás de uma cadeia de condições, e não logo na primeira bifurcação.");
    }

    /** Vinte sementes, as duas estratégias, mesmo orçamento: a comparação honesta não se apoia numa execução só. */
    private static void comparar() {
        for (boolean guiado : new boolean[]{false, true}) {
            int achou = 0;
            long soma = 0;
            for (long semente = 1; semente <= 20; semente++) {
                Fuzzer.Relatorio r = new Fuzzer(semente, FuzzingDemo::parseLegado).executar(guiado, SEMENTES, 50_000);
                if (r.falha() != null) {
                    achou++;
                    soma += r.execucoes();
                }
            }
            Console.say("%s: achou em %d de 20 sementes, média de %s execuções até a falha",
                    guiado ? "guiado    " : "aleatório ", achou, achou == 0 ? "—" : String.valueOf(soma / achou));
        }
    }

    private static String descrever(Fuzzer.Relatorio r) {
        return "execuções " + r.execucoes() + ", marcas de cobertura " + r.marcasCobertas()
                + ", falha: " + (r.falha() == null ? "nenhuma" : r.falha().excecao());
    }

    private static void cenario3Corrigido() {
        Console.title("3. A correção: o mesmo fuzzer, com o mesmo orçamento, no parser corrigido");
        Fuzzer.Relatorio r = new Fuzzer(7, s -> new ParserDeLinhaCorrigido().parse(s)).executar(true, SEMENTES, 50_000);
        Console.say("%s", descrever(r));
        Console.say("sem falha não quer dizer correto: o fuzzer só prova o que explorou. Os testes de exemplo continuam necessários.");
    }

    private FuzzingDemo() {
    }
}
