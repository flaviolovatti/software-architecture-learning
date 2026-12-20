package softwarearchitecture.architecture.fitness.after;

import java.util.List;

// <region contract>
/** Uma regra de arquitetura escrita como código: recebe uma fotografia do sistema e diz o que está errado. */
@FunctionalInterface
public interface FitnessFunction {

    record Resultado(boolean ok, List<String> achados) {
        public static Resultado passou() {
            return new Resultado(true, List.of());
        }

        public static Resultado falhou(List<String> achados) {
            return new Resultado(achados.isEmpty(), achados);
        }
    }

    Resultado avaliar(Snapshot s);
}
// </region>
