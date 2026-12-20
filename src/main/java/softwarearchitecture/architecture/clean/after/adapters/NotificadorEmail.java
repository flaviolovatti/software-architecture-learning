package softwarearchitecture.architecture.clean.after.adapters;

import softwarearchitecture.architecture.clean.after.domain.Reserva;
import softwarearchitecture.architecture.clean.after.usecase.ReservarSala;

import java.util.ArrayList;
import java.util.List;

/** Adaptador de saída: "envia" e-mail guardando o texto numa lista. */
public final class NotificadorEmail implements ReservarSala.Notificador {

    public final List<String> enviados = new ArrayList<>();

    @Override
    public void reservaConfirmada(Reserva r) {
        enviados.add("para " + r.pessoa() + ": sala " + r.sala() + " reservada às " + r.inicio().toLocalTime());
    }
}
