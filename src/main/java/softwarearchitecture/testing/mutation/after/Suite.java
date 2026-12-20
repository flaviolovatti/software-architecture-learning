package softwarearchitecture.testing.mutation.after;

import java.lang.reflect.Method;
import java.util.List;

/** Um conjunto de testes de tabela. Roda contra qualquer versão de {@code calcular} e diz qual caso falhou primeiro. */
public final class Suite {

    private final String nome;
    private final List<Caso> casos;

    public Suite(String nome, List<Caso> casos) {
        this.nome = nome;
        this.casos = casos;
    }

    public String nome() {
        return nome;
    }

    public int tamanho() {
        return casos.size();
    }

    /** null se todos os casos passam; senão o nome do primeiro que acusou diferença. */
    public String primeiraFalha(Method calcular) {
        for (Caso c : casos) {
            try {
                long obtido = (long) calcular.invoke(null, c.pesoGramas(), c.expresso());
                if (obtido != c.esperado()) return c.nome();
            } catch (ReflectiveOperationException e) {
                return c.nome();
            }
        }
        return null;
    }

    // <region suites>
    public static Suite fraca() {
        return new Suite("fraca", List.of(
                new Caso("leve", 100, false, 1200),
                new Caso("pesado", 1000, false, 1900),
                new Caso("leve expresso", 100, true, 2400)));
    }

    public static Suite forte() {
        return new Suite("forte", List.of(
                new Caso("leve", 100, false, 1200),
                new Caso("limite 500", 500, false, 1200),
                new Caso("logo acima de 500", 501, false, 1900),
                new Caso("pesado", 1000, false, 1900),
                new Caso("limite 5000", 5000, false, 1900),
                new Caso("logo acima de 5000", 5001, false, 2700),
                new Caso("leve expresso", 100, true, 2400),
                new Caso("pesadíssimo expresso", 9000, true, 5400)));
    }
    // </region>
}
