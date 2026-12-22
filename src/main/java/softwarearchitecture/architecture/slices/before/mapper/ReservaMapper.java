package softwarearchitecture.architecture.slices.before.mapper;

import softwarearchitecture.architecture.slices.Reserva;
import softwarearchitecture.architecture.slices.before.dto.ReservaDto;

import java.util.List;

/** Converte a entidade no DTO. Toda funcionalidade que devolve reservas passa por aqui. */
public final class ReservaMapper {

    public ReservaDto paraDto(Reserva r) {
        return new ReservaDto(r.id(), r.sala(), r.pessoa(), r.inicio(), r.fim(), r.cancelada());
    }

    public List<ReservaDto> paraDtos(List<Reserva> rs) {
        return rs.stream().map(this::paraDto).toList();
    }
}
