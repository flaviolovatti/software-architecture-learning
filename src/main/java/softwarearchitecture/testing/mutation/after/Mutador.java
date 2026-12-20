package softwarearchitecture.testing.mutation.after;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Gera mutantes do texto-fonte: um operador ou constante trocado por vez, dentro de {@code // <mutar> ... // </mutar>}. */
public final class Mutador {

    private Mutador() {
    }

    // <region mutador>
    private static final Pattern ALVO = Pattern.compile("<=|>=|\\+=|\\*|>|<|\\b\\d+\\b");

    public static List<Mutante> gerar(String fonte) {
        int ini = fonte.indexOf('\n', fonte.indexOf("// <mutar>"));          // começa depois da linha do marcador
        int fim = fonte.indexOf("// </mutar>");
        List<Mutante> mutantes = new ArrayList<>();
        Matcher m = ALVO.matcher(fonte.substring(ini, fim));
        while (m.find()) {
            String original = m.group();
            String trocado = trocar(original);
            int de = ini + m.start(), ate = ini + m.end();
            String codigo = fonte.substring(0, de) + trocado + fonte.substring(ate);
            int linha = (int) fonte.substring(0, de).chars().filter(c -> c == '\n').count() + 1;
            mutantes.add(new Mutante(mutantes.size() + 1, linha, original.trim(), trocado.trim(), codigo));
        }
        return mutantes;
    }

    private static String trocar(String op) {
        return switch (op) {
            case "<=" -> "<";
            case ">=" -> ">";
            case ">" -> ">=";
            case "<" -> "<=";
            case "+=" -> "-=";
            case "*" -> "/";
            default -> String.valueOf(Long.parseLong(op) + 1);
        };
    }
    // </region>

    public static String lerFonte() {
        try {
            return Files.readString(Path.of("src/main/java/softwarearchitecture/testing/mutation/after/Frete.java"));
        } catch (java.io.IOException e) {
            throw new IllegalStateException("rode a partir da raiz do projeto: " + e.getMessage(), e);
        }
    }
}
