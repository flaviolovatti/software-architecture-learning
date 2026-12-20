package softwarearchitecture.architecture.fitness.after;

import java.util.List;
import java.util.Set;

/** Uma fotografia do sistema num commit: estrutura, contrato público e medidas de execução. */
public record Snapshot(List<Classe> classes, Set<String> apiPublica, List<Double> latenciasMs) {
}
