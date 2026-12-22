package softwarearchitecture.testing.fuzzing.after;

import java.util.HashSet;
import java.util.Set;

/**
 * Cobertura feita à mão: cada ramo do código alvo chama {@code marca}. O fuzzer usa o conjunto de marcas de cada entrada
 * como sinal: uma entrada que marca algo novo entra no corpus, porque chegou a um lugar do código que ainda não tinha sido tocado.
 */
public final class Cobertura {

    private static final Set<String> atual = new HashSet<>();

    private Cobertura() {
    }

    public static void marca(String id) {
        atual.add(id);
    }

    public static void iniciar() {
        atual.clear();
    }

    public static Set<String> coletar() {
        return Set.copyOf(atual);
    }
}
