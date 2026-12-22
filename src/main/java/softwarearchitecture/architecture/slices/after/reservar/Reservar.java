package softwarearchitecture.architecture.slices.after.reservar;

import softwarearchitecture.architecture.slices.Reserva;
import softwarearchitecture.architecture.slices.Resposta;
import softwarearchitecture.architecture.slices.after.Reservas;

import java.time.LocalDateTime;

/** A fatia de reservar: o pedido, a regra e a gravação, num arquivo. */
public final class Reservar {

    private final Reservas reservas;

    public Reservar(Reservas reservas) {
        this.reservas = reservas;
    }

    // <region reservar>
    public Resposta executar(String sala, String pessoa, LocalDateTime inicio, int minutos) {
        LocalDateTime fim = inicio.plusMinutes(minutos);
        String recusa = Reserva.validar(inicio, fim);                  // a regra de horário é do domínio
        if (recusa != null) {
            return Resposta.recusada(recusa);
        }
        for (Reserva outra : reservas.daSala(sala)) {
            if (!outra.cancelada() && outra.conflitaCom(inicio, fim)) {   // o que bloqueia a sala, para reservar
                return Resposta.recusada("sala ocupada por " + outra.pessoa());
            }
        }
        Reserva nova = new Reserva(reservas.novoId(), sala, pessoa, inicio, fim, null);
        reservas.gravar(nova);
        return Resposta.ok(nova.id());
    }
    // </region>
}
