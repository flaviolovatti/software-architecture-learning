package softwarearchitecture.testing.contract.after;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Roda do lado do provedor, no pipeline: confere a resposta real contra cada contrato publicado. */
public final class Verificador {

    private Verificador() {
    }

    // <region verificador>
    public static List<String> verificar(Contrato contrato, Map<String, Object> resposta) {
        List<String> quebras = new ArrayList<>();
        for (Expectativa e : contrato.espera()) {
            Object valor = buscar(resposta, e.caminho());
            if (valor == null) {
                quebras.add(contrato.consumidor() + " precisa de '" + e.caminho() + "' e o campo não existe mais");
            } else if (!e.tipo().isInstance(valor)) {
                quebras.add(contrato.consumidor() + " espera '" + e.caminho() + "' como " + e.tipo().getSimpleName()
                        + " e veio " + valor.getClass().getSimpleName());
            }
        }
        return quebras;
    }

    @SuppressWarnings("unchecked")
    private static Object buscar(Map<String, Object> raiz, String caminho) {
        Object atual = raiz;
        for (String parte : caminho.split("\\.")) {
            if (!(atual instanceof Map<?, ?> m)) return null;
            atual = ((Map<String, Object>) m).get(parte);
        }
        return atual;
    }
    // </region>
}
