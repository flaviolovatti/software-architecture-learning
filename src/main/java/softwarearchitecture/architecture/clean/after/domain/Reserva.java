package softwarearchitecture.architecture.clean.after.domain;

import java.time.Duration;
import java.time.LocalDateTime;

// <region domain>
/** Entidade: as regras que valem para qualquer sistema de reservas, com ou sem web, com ou sem banco. */
public record Reserva(String sala, String pessoa, LocalDateTime inicio, Duration duracao) {

    public Reserva {
        long min = duracao.toMinutes();
        if (min < 15 || min > 240) throw new RegraViolada("duração deve ficar entre 15 e 240 minutos");
        if (inicio.getHour() < 8 || inicio.plus(duracao).isAfter(inicio.toLocalDate().atTime(18, 0)))
            throw new RegraViolada("fora do horário comercial (8h às 18h)");
    }

    public LocalDateTime fim() {
        return inicio.plus(duracao);
    }

    public boolean conflitaCom(Reserva outra) {
        return sala.equals(outra.sala) && inicio.isBefore(outra.fim()) && outra.inicio.isBefore(fim());
    }
}
// </region>
