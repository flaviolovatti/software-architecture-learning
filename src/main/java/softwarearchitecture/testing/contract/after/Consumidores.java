package softwarearchitecture.testing.contract.after;

import java.util.List;
import java.util.Map;

/** Dois consumidores reais, cada um com o seu pedaço da resposta. */
public final class Consumidores {

    private Consumidores() {
    }

    // <region consumidores>
    public static final Contrato LOJA = new Contrato("Loja", "GET /pagamentos/{id}", List.of(
            new Expectativa("id", String.class),
            new Expectativa("status", String.class),
            new Expectativa("valor.centavos", Long.class)));

    public static final Contrato CONTABILIDADE = new Contrato("Contabilidade", "GET /pagamentos/{id}", List.of(
            new Expectativa("id", String.class),
            new Expectativa("valor.centavos", Long.class),
            new Expectativa("taxa.centavos", Long.class)));
    // </region>

    /** O pedaço do código da Loja que lê a resposta: é isto que quebra em produção quando o campo some. */
    @SuppressWarnings("unchecked")
    public static String statusNaLoja(Map<String, Object> resposta) {
        Object s = resposta.get("status");
        if (s == null) throw new IllegalStateException("a Loja lançou NullPointerException: 'status' veio ausente");
        return s.toString();
    }
}
