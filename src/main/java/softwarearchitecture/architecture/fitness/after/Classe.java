package softwarearchitecture.architecture.fitness.after;

import java.util.Set;

/** Uma classe do código, vista de fora: em que camada está, quantas linhas tem e quem ela usa. */
public record Classe(String nome, String camada, int linhas, Set<String> usa) {
}
