package softwarearchitecture.architecture.slices.after.agenda;

import softwarearchitecture.architecture.slices.Reserva;
import softwarearchitecture.architecture.slices.after.Reservas;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** A fatia da agenda: uma leitura, que monta direto o que a tela mostra, sem DTO nem mapper no meio. */
public final class AgendaDoDia {

    private final Reservas reservas;

    public AgendaDoDia(Reservas reservas) {
        this.reservas = reservas;
    }

    public List<String> executar(String sala, LocalDate dia) {
        return reservas.daSala(sala).stream()
                .filter(r -> !r.cancelada() && r.inicio().toLocalDate().equals(dia))
                .sorted(Comparator.comparing(Reserva::inicio))
                .map(r -> String.format("%s–%s %s", r.inicio().toLocalTime(), r.fim().toLocalTime(), r.pessoa()))
                .toList();
    }
}
