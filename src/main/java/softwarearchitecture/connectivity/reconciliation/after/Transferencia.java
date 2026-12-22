package softwarearchitecture.connectivity.reconciliation.after;

import softwarearchitecture.connectivity.simulator.Operacao;

import java.time.LocalDate;

/** Uma transferência como a plataforma a registrou, com a data em que o contrato diz que ela liquida. */
public record Transferencia(String referencia, String cliente, long centavos, Operacao operacao, LocalDate liquidacaoEsperada) {
}
