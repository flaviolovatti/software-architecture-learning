package softwarearchitecture.connectivity.statemachine.after.dominio;

import java.util.EnumSet;
import java.util.Set;

// <region estado>
/**
 * Os estados canônicos de uma transferência: só os que mudam uma decisão da plataforma.
 * "Recebido" e "em processamento" do banco são o mesmo ENVIADA aqui, porque nada muda entre os dois.
 */
public enum Estado {
    CRIADA, ENVIADA, LIQUIDADA, REJEITADA, DEVOLVIDA;

    /**
     * Para onde se pode ir a partir daqui. Pular etapas é permitido (um aviso intermediário pode se perder),
     * por isso a tabela já inclui os saltos: de CRIADA dá para ir direto a LIQUIDADA.
     */
    public Set<Estado> proximos() {
        return switch (this) {
            case CRIADA -> EnumSet.of(ENVIADA, LIQUIDADA, DEVOLVIDA, REJEITADA);
            case ENVIADA -> EnumSet.of(LIQUIDADA, DEVOLVIDA, REJEITADA);
            case LIQUIDADA -> EnumSet.of(DEVOLVIDA);
            case REJEITADA, DEVOLVIDA -> EnumSet.noneOf(Estado.class);      // finais
        };
    }

    /** Este estado já ficou para trás de {@code atual}? Como a tabela inclui os saltos, basta olhar os próximos. */
    public boolean ficouParaTrasDe(Estado atual) {
        return proximos().contains(atual);
    }
}
// </region>
