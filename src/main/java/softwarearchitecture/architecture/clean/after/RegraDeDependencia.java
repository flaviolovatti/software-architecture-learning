package softwarearchitecture.architecture.clean.after;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

// <region rule>
/**
 * A regra de dependência da Clean Architecture como código: classes de dentro (domínio e casos de uso)
 * não podem mencionar tipos de fora (adaptadores). Lê campos, construtores e métodos por reflexão.
 */
public final class RegraDeDependencia {

    private RegraDeDependencia() {
    }

    /** Retorna as violações no formato "Classe → TipoDeFora (onde)". Lista vazia = regra respeitada. */
    public static List<String> violacoes(String pacoteDeFora, Class<?>... dentro) {
        List<String> achadas = new ArrayList<>();
        for (Class<?> c : dentro) {
            for (Field f : c.getDeclaredFields()) confere(c, f.getType(), "campo " + f.getName(), pacoteDeFora, achadas);
            for (Constructor<?> k : c.getDeclaredConstructors())
                for (Class<?> p : k.getParameterTypes()) confere(c, p, "construtor", pacoteDeFora, achadas);
            for (Method m : c.getDeclaredMethods()) {
                confere(c, m.getReturnType(), "retorno de " + m.getName(), pacoteDeFora, achadas);
                for (Class<?> p : m.getParameterTypes()) confere(c, p, "parâmetro de " + m.getName(), pacoteDeFora, achadas);
            }
        }
        return achadas;
    }

    private static void confere(Class<?> origem, Class<?> usado, String onde, String pacoteDeFora, List<String> achadas) {
        if (usado.getPackageName().startsWith(pacoteDeFora))
            achadas.add(origem.getSimpleName() + " → " + usado.getSimpleName() + " (" + onde + ")");
    }

    @SafeVarargs
    public static <T> List<T> juntar(List<T>... listas) {
        return Stream.of(listas).flatMap(List::stream).toList();
    }
}
// </region>
