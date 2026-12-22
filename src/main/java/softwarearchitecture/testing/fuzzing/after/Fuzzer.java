package softwarearchitecture.testing.fuzzing.after;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

/**
 * Fuzzer com feedback de cobertura. Com {@code guiado = true}, entradas que atingem marcas novas entram no corpus
 * e são mutadas de novo. Com {@code guiado = false}, cada mutação parte sempre da semente: a versão aleatória pura.
 */
public final class Fuzzer {

    public record Falha(String entrada, String excecao) {
    }

    public record Relatorio(int execucoes, int marcasCobertas, Falha falha) {
    }

    private static final String ALFABETO = "0123456789ABCTXZ|/ -";

    private final Random rnd;
    private final Function<String, Object> alvo;

    public Fuzzer(long semente, Function<String, Object> alvo) {
        this.rnd = new Random(semente);
        this.alvo = alvo;
    }

    /**
     * Roda o alvo com uma entrada. Devolve o nome da classe da exceção se for um defeito, ou null.
     * IllegalArgumentException é a recusa declarada do parser (linha inválida): não é defeito, é o contrato.
     */
    public static String excecaoDe(Function<String, Object> alvo, String entrada) {
        try {
            alvo.apply(entrada);
            return null;
        } catch (IllegalArgumentException recusaDeclarada) {
            return null;
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName();                  // só a classe: a mensagem muda com o tamanho da entrada
        }
    }

    public Relatorio executar(boolean guiado, List<String> sementes, int orcamento) {
        List<String> corpus = new ArrayList<>(sementes);
        Set<String> marcas = new HashSet<>();
        for (int i = 1; i <= orcamento; i++) {
            String base = guiado ? corpus.get(rnd.nextInt(corpus.size())) : sementes.get(rnd.nextInt(sementes.size()));
            String entrada = mutar(base);
            Cobertura.iniciar();
            String erro = excecaoDe(alvo, entrada);
            Set<String> novas = Cobertura.coletar();
            if (erro != null) {
                return new Relatorio(i, marcas.size(), new Falha(minimizar(entrada, erro), erro));
            }
            if (marcas.addAll(novas) && guiado) corpus.add(entrada);
        }
        return new Relatorio(orcamento, marcas.size(), null);
    }

    private String mutar(String s) {
        StringBuilder b = new StringBuilder(s);
        int operacoes = 1 + rnd.nextInt(3);
        for (int k = 0; k < operacoes; k++) {
            int op = rnd.nextInt(3);
            char c = ALFABETO.charAt(rnd.nextInt(ALFABETO.length()));
            if (op == 0 || b.length() == 0) b.insert(rnd.nextInt(b.length() + 1), c);
            else if (op == 1) b.setCharAt(rnd.nextInt(b.length()), c);
            else b.deleteCharAt(rnd.nextInt(b.length()));
        }
        return b.toString();
    }

    /** Remove caracteres enquanto a mesma exceção continuar acontecendo: a entrada mínima para reproduzir o defeito. */
    private String minimizar(String entrada, String erro) {
        String atual = entrada;
        boolean mudou = true;
        while (mudou) {
            mudou = false;
            for (int i = 0; i < atual.length(); i++) {
                String candidata = atual.substring(0, i) + atual.substring(i + 1);
                if (erro.equals(excecaoDe(alvo, candidata))) {
                    atual = candidata;
                    mudou = true;
                    break;
                }
            }
        }
        return atual;
    }
}
