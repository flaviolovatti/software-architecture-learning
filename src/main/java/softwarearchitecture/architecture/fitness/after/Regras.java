package softwarearchitecture.architecture.fitness.after;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Um catálogo de fitness functions prontas. Cada uma é uma regra que alguém já quebrou uma vez. */
public final class Regras {

    private Regras() {
    }

    // <region rules>
    /** Estrutural: a camada de dentro não pode usar a de fora. Ordem: menor número = mais interna. */
    public static FitnessFunction camadasRespeitadas(Map<String, Integer> ordem) {
        return s -> {
            List<String> achados = new ArrayList<>();
            Map<String, Classe> porNome = new java.util.HashMap<>();
            s.classes().forEach(c -> porNome.put(c.nome(), c));
            for (Classe c : s.classes())
                for (String usada : c.usa()) {
                    Classe alvo = porNome.get(usada);
                    if (alvo != null && ordem.get(c.camada()) < ordem.get(alvo.camada()))
                        achados.add(c.nome() + " (" + c.camada() + ") usa " + alvo.nome() + " (" + alvo.camada() + ")");
                }
            return FitnessFunction.Resultado.falhou(achados);
        };
    }

    /** De tamanho: classes grandes demais costumam fazer mais de uma coisa. */
    public static FitnessFunction tamanhoMaximoDeClasse(int maximo) {
        return s -> FitnessFunction.Resultado.falhou(s.classes().stream()
                .filter(c -> c.linhas() > maximo)
                .map(c -> c.nome() + " tem " + c.linhas() + " linhas (máximo " + maximo + ")").toList());
    }

    /** De contrato: o que já era público em uma versão anterior não pode sumir. */
    public static FitnessFunction apiCompativel(Set<String> versaoAnterior) {
        return s -> FitnessFunction.Resultado.falhou(versaoAnterior.stream()
                .filter(m -> !s.apiPublica().contains(m)).sorted()
                .map(m -> "removido da API pública: " + m).toList());
    }

    /** De execução: o percentil 95 da latência tem um orçamento. */
    public static FitnessFunction latenciaP95(double maximoMs) {
        return s -> {
            List<Double> ordenadas = s.latenciasMs().stream().sorted(Comparator.naturalOrder()).toList();
            double p95 = ordenadas.get((int) Math.ceil(0.95 * ordenadas.size()) - 1);
            return FitnessFunction.Resultado.falhou(p95 > maximoMs ? List.of("p95 = " + p95 + " ms (orçamento " + maximoMs + " ms)") : List.of());
        };
    }
    // </region>
}
