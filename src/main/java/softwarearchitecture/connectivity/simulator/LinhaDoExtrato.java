package softwarearchitecture.connectivity.simulator;

import java.time.LocalDate;

/**
 * Uma linha do extrato de liquidação: o dinheiro que de fato saiu da conta da plataforma no banco, ou voltou.
 * A referência é a da transferência que a plataforma mandou.
 */
public record LinhaDoExtrato(LocalDate data, String referencia, Tipo tipo, long centavos) {

    public enum Tipo {
        /** A transferência liquidou: o dinheiro saiu. */
        DEBITO,
        /** A tarifa do banco por uma TED. */
        TARIFA,
        /** O banco de destino devolveu (conta encerrada, por exemplo): o dinheiro voltou. */
        DEVOLUCAO
    }
}
