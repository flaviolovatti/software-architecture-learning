package softwarearchitecture.testing.contract.after;

import java.util.LinkedHashMap;
import java.util.Map;

/** Do lado do consumidor: monta uma resposta mínima a partir do contrato, para testar a Loja sem o provedor no ar. */
public final class Simulado {

    private Simulado() {
    }

    // <region simulado>
    @SuppressWarnings("unchecked")
    public static Map<String, Object> respostaDo(Contrato c) {
        Map<String, Object> raiz = new LinkedHashMap<>();
        for (Expectativa e : c.espera()) {
            String[] partes = e.caminho().split("\\.");
            Map<String, Object> atual = raiz;
            for (int i = 0; i < partes.length - 1; i++) {
                atual = (Map<String, Object>) atual.computeIfAbsent(partes[i], k -> new LinkedHashMap<String, Object>());
            }
            atual.put(partes[partes.length - 1], exemplo(e.tipo()));
        }
        return raiz;
    }

    private static Object exemplo(Class<?> tipo) {
        if (tipo == Long.class) return 1L;
        return "exemplo";
    }
    // </region>
}
