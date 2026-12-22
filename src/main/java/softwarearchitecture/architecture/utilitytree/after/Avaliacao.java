package softwarearchitecture.architecture.utilitytree.after;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

/**
 * Pontua cada candidata pela soma das notas ponderadas pela importância. Os pesos são o que a árvore decide,
 * e por isso a avaliação também varre cada peso para mostrar com que peso a vencedora muda (sensibilidade aos pesos).
 */
public final class Avaliacao {

    private final List<Atributo> arvore;
    private final List<Candidata> candidatas;

    public Avaliacao(List<Atributo> arvore, List<Candidata> candidatas) {
        this.arvore = arvore;
        this.candidatas = candidatas;
    }

    public int pontuacao(Candidata c, Map<String, Integer> pesos) {
        return arvore.stream().mapToInt(a -> pesos.get(a.id()) * c.notas().get(a.id())).sum();
    }

    public Candidata vencedora(Map<String, Integer> pesos) {
        return candidatas.stream().max(Comparator.comparingInt((ToIntFunction<Candidata>) c -> pontuacao(c, pesos))).orElseThrow();
    }

    public Map<String, Integer> pesosDaArvore() {
        return arvore.stream().collect(java.util.stream.Collectors.toMap(Atributo::id, Atributo::importancia));
    }

    /**
     * Varre o peso de um atributo de 0 a 10 e devolve as faixas em que a vencedora muda, como "peso 5 a 10 → X".
     * Mostra a direção em que a escolha muda, que é o que o time precisa discutir.
     */
    public java.util.List<String> faixasDeVirada(String id, Map<String, Integer> pesosBase) {
        Candidata base = vencedora(pesosBase);
        java.util.List<String> out = new java.util.ArrayList<>();
        int inicio = -1;
        String nome = null;
        for (int p = 0; p <= 11; p++) {
            String v = null;
            if (p <= 10) {
                Map<String, Integer> teste = new java.util.HashMap<>(pesosBase);
                teste.put(id, p);
                String vencedora = vencedora(teste).nome();
                if (!vencedora.equals(base.nome())) v = vencedora;
            }
            if (v != null && v.equals(nome)) continue;
            if (nome != null) {
                int ultimo = p - 1;
                out.add((inicio == ultimo ? "peso " + inicio : "peso " + inicio + " a " + ultimo) + " → " + nome);
            }
            inicio = p;
            nome = v;
        }
        return out;
    }
}
