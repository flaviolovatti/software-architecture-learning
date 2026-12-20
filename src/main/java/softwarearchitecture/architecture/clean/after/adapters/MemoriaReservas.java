package softwarearchitecture.architecture.clean.after.adapters;

import softwarearchitecture.architecture.clean.after.domain.Reserva;
import softwarearchitecture.architecture.clean.after.usecase.ReservarSala;

import java.util.ArrayList;
import java.util.List;

/** Adaptador de saída: guarda em memória. Usado nos testes e nas demos. */
public final class MemoriaReservas implements ReservarSala.Reservas {

    private final List<Reserva> guardadas = new ArrayList<>();

    @Override
    public List<Reserva> daSala(String sala) {
        return guardadas.stream().filter(r -> r.sala().equals(sala)).toList();
    }

    @Override
    public void salvar(Reserva reserva) {
        guardadas.add(reserva);
    }
}
