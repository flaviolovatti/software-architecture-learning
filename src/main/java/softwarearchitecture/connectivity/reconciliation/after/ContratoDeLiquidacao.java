package softwarearchitecture.connectivity.reconciliation.after;

import softwarearchitecture.connectivity.simulator.Operacao;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * O que o contrato com o Boreal diz: quando cada transferência liquida e quanto custa. É a cópia da plataforma
 * das regras do banco; se o banco muda a regra sem avisar, a conciliação é quem percebe.
 */
public final class ContratoDeLiquidacao {

    private static final LocalTime CORTE_DA_TED = LocalTime.of(16, 30);

    // <region contrato>
    public LocalDate liquidacaoEsperada(Operacao operacao, LocalDateTime enviadaEm) {
        if (operacao == Operacao.CONVENCIONAL && enviadaEm.toLocalTime().isAfter(CORTE_DA_TED)) {
            return proximoDiaUtil(enviadaEm.toLocalDate());      // TED depois do corte: D+1 útil
        }
        return enviadaEm.toLocalDate();                          // instantânea, ou TED antes do corte: D+0
    }

    public long tarifa(Operacao operacao) {
        return operacao == Operacao.CONVENCIONAL ? 850 : 0;
    }
    // </region>

    static LocalDate proximoDiaUtil(LocalDate dia) {
        LocalDate d = dia.plusDays(1);
        while (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) {
            d = d.plusDays(1);
        }
        return d;
    }
}
