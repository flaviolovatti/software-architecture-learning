package softwarearchitecture.testing.property.after;

import java.util.List;
import java.util.Random;

/** Sabe criar valores aleatórios de um tipo e sabe propor versões menores de um valor (o encolhimento). */
public interface Gerador<T> {

    T gerar(Random r);

    /** Candidatos estritamente mais simples que {@code v}. Vazio quando não há mais como simplificar. */
    default List<T> encolher(T v) {
        return List.of();
    }
}
