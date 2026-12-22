package softwarearchitecture.connectivity.simulator;

import java.time.Instant;

/** O que chega do banco: um código e um detalhe no formato dele, sobre uma transferência nossa. */
public record MensagemDoBanco(String banco, String idTransferencia, Operacao operacao,
                              String codigo, String detalhe, Instant instante) {
}
