package softwarearchitecture.architecture.slices.after.ocupacao;

import softwarearchitecture.architecture.slices.Reserva;
import softwarearchitecture.architecture.slices.after.Reservas;

import java.time.YearMonth;

/** A fatia da ocupação: um relatório, com a sua própria definição do que conta. */
public class OcupacaoDoMes {

    private final Reservas reservas;

    public OcupacaoDoMes(Reservas reservas) {
        this.reservas = reservas;
    }

    public double executar(String sala, YearMonth mes) {
        return reservas.daSala(sala).stream()
                .filter(r -> YearMonth.from(r.inicio()).equals(mes) && conta(r))
                .mapToDouble(Reserva::horas).sum();
    }

    /** O que conta como ocupado, para este relatório. */
    protected boolean conta(Reserva r) {
        return !r.cancelada();
    }
}
