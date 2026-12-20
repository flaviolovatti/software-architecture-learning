package softwarearchitecture.testing.contract.after;

import java.util.LinkedHashMap;
import java.util.Map;

/** As versões da resposta do serviço de Pagamentos, uma por mudança candidata. */
public final class Provedor {

    private Provedor() {
    }

    private static Map<String, Object> base() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", "pg_77");
        r.put("status", "APROVADO");
        r.put("valor", Map.of("centavos", 15990L, "moeda", "BRL"));
        r.put("taxa", Map.of("centavos", 320L));
        r.put("detalhesInternos", "lote=7;fila=b");
        return r;
    }

    public static Map<String, Object> atual() {
        return base();
    }

    /** Renomeia status para situacao e remove a taxa. */
    public static Map<String, Object> renomeiaEMexeNaTaxa() {
        Map<String, Object> r = base();
        r.put("situacao", r.remove("status"));
        r.remove("taxa");
        return r;
    }

    /** Acrescenta um campo e apaga o que ninguém usa. */
    public static Map<String, Object> compativel() {
        Map<String, Object> r = base();
        r.put("metodo", "PIX");
        r.remove("detalhesInternos");
        return r;
    }

    /** Muda o tipo do valor de número para texto. */
    public static Map<String, Object> mudaOTipo() {
        Map<String, Object> r = base();
        r.put("valor", Map.of("centavos", "15990", "moeda", "BRL"));
        return r;
    }
}
