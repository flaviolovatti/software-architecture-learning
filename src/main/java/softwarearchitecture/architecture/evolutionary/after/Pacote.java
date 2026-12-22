package softwarearchitecture.architecture.evolutionary.after;

import java.util.Set;

/** Um pacote de uma release, com os pacotes de que ele depende. */
public record Pacote(String nome, Set<String> dependencias) {
}
