package softwarearchitecture.architecture.slices.after.remarcar;

import softwarearchitecture.architecture.slices.Reserva;
import softwarearchitecture.architecture.slices.Resposta;
import softwarearchitecture.architecture.slices.after.Reservas;

import java.time.LocalDateTime;

/** A fatia de remarcar. A checagem de conflito se parece com a de reservar, e é de propósito que não é a mesma. */
public final class Remarcar {

    private final Reservas reservas;

    public Remarcar(Reservas reservas) {
        this.reservas = reservas;
    }

    public Resposta executar(long id, LocalDateTime novoInicio) {
        Reserva r = reservas.ler(id).remarcar(novoInicio);
        String recusa = Reserva.validar(r.inicio(), r.fim());
        if (recusa != null) {
            return Resposta.recusada(recusa);
        }
        for (Reserva outra : reservas.daSala(r.sala())) {
            if (outra.id() != id && !outra.cancelada() && outra.conflitaCom(r.inicio(), r.fim())) {
                return Resposta.recusada("sala ocupada por " + outra.pessoa());
            }
        }
        reservas.gravar(r);
        return Resposta.ok(id);
    }
}
