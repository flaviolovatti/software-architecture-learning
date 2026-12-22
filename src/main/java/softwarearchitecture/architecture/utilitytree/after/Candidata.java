package softwarearchitecture.architecture.utilitytree.after;

import java.util.Map;

/** Uma arquitetura candidata, com a nota (1 a 5) que ela recebe em cada cenário da árvore. */
public record Candidata(String nome, Map<String, Integer> notas) {
}
