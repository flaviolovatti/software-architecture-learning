package softwarearchitecture.architecture.fitness.after;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** O que roda a cada commit: todas as fitness functions, com a catraca para dívidas que já existiam. */
public final class Esteira {

    private final Map<String, FitnessFunction> regras = new LinkedHashMap<>();
    private final Map<String, Integer> dividaAceita = new LinkedHashMap<>();

    public Esteira regra(String nome, FitnessFunction f) {
        regras.put(nome, f);
        return this;
    }

    // <region ratchet>
    /**
     * Catraca: o legado já tem N violações desta regra. Elas são aceitas, mas nenhuma nova entra
     * e o número só pode descer.
     */
    public Esteira regraComCatraca(String nome, FitnessFunction f, int violacoesAceitas) {
        regras.put(nome, f);
        dividaAceita.put(nome, violacoesAceitas);
        return this;
    }

    public Relatorio executar(Snapshot s) {
        Map<String, FitnessFunction.Resultado> resultados = new LinkedHashMap<>();
        boolean passou = true;
        for (var e : regras.entrySet()) {
            FitnessFunction.Resultado r = e.getValue().avaliar(s);
            int limite = dividaAceita.getOrDefault(e.getKey(), 0);
            boolean ok = r.achados().size() <= limite;
            resultados.put(e.getKey(), new FitnessFunction.Resultado(ok, r.achados()));
            passou &= ok;
        }
        return new Relatorio(passou, resultados, dividaAceita);
    }
    // </region>

    public record Relatorio(boolean passou, Map<String, FitnessFunction.Resultado> resultados, Map<String, Integer> dividaAceita) {
        public List<String> falhas() {
            return resultados.entrySet().stream().filter(e -> !e.getValue().ok()).map(Map.Entry::getKey).toList();
        }
    }
}
