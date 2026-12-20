package softwarearchitecture.testing.contract.before;

import java.util.LinkedHashMap;
import java.util.Map;

/** O provedor e a loja conversando por convenção: nada impede que uma mudança "inofensiva" derrube o consumidor. */
public final class PagamentosV1ESuaMudanca {

    private PagamentosV1ESuaMudanca() {
    }

    // <region before>
    /** Resposta que a Loja conhece. */
    public static Map<String, Object> respostaV1() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", "pg_77");
        r.put("status", "APROVADO");
        r.put("valor", Map.of("centavos", 15990L, "moeda", "BRL"));
        return r;
    }

    /** Resposta depois que o time de Pagamentos "organizou" os nomes. Os testes do provedor continuam verdes. */
    public static Map<String, Object> respostaOrganizada() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", "pg_77");
        r.put("situacao", "APROVADO");              // era "status"
        r.put("valor", Map.of("centavos", 15990L, "moeda", "BRL"));
        return r;
    }
    // </region>
}
