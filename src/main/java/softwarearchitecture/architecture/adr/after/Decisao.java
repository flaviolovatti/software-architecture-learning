package softwarearchitecture.architecture.adr.after;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Um registro de decisão de arquitetura. O número é a identidade; a substituição aponta para outro registro. */
public record Decisao(int numero, String titulo, Estado estado, Optional<Integer> substituidaPor,
                      Set<String> atributosDeQualidade, List<String> alternativas, String consequencias) {

    public enum Estado { PROPOSTA, ACEITA, SUBSTITUIDA, REJEITADA }
}
