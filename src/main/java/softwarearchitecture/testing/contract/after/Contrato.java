package softwarearchitecture.testing.contract.after;

import java.util.List;

/** O que um consumidor específico espera de uma chamada: nada além disso entra no contrato. */
public record Contrato(String consumidor, String chamada, List<Expectativa> espera) {
}
