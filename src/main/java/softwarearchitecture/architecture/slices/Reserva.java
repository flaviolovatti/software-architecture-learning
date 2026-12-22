package softwarearchitecture.architecture.slices;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * O domínio, igual nas duas organizações: uma reserva de sala, com as regras que valem para qualquer funcionalidade.
 * Ela só existe em horário comercial e conflita com outra que se sobreponha a ela.
 */
public record Reserva(long id, String sala, String pessoa, LocalDateTime inicio, LocalDateTime fim, LocalDateTime canceladaEm) {

    public static final LocalTime ABRE = LocalTime.of(8, 0);
    public static final LocalTime FECHA = LocalTime.of(20, 0);

    /** Devolve o motivo da recusa, ou {@code null} se o horário vale. */
    public static String validar(LocalDateTime inicio, LocalDateTime fim) {
        if (!fim.isAfter(inicio)) {
            return "fim antes do início";
        }
        if (inicio.toLocalTime().isBefore(ABRE) || fim.toLocalTime().isAfter(FECHA) || !fim.toLocalDate().equals(inicio.toLocalDate())) {
            return "fora do horário comercial";
        }
        return null;
    }

    public boolean cancelada() {
        return canceladaEm != null;
    }

    public boolean conflitaCom(LocalDateTime outroInicio, LocalDateTime outroFim) {
        return inicio.isBefore(outroFim) && outroInicio.isBefore(fim);
    }

    /** Cancelada com menos de 24 horas de antecedência: a sala ficou guardada e ninguém usou. */
    public boolean noShow() {
        return cancelada() && Duration.between(canceladaEm, inicio).toHours() < 24;
    }

    public double horas() {
        return Duration.between(inicio, fim).toMinutes() / 60.0;
    }

    public Reserva cancelar(LocalDateTime agora) {
        return new Reserva(id, sala, pessoa, inicio, fim, agora);
    }

    public Reserva remarcar(LocalDateTime novoInicio) {
        return new Reserva(id, sala, pessoa, novoInicio, novoInicio.plus(Duration.between(inicio, fim)), canceladaEm);
    }
}
