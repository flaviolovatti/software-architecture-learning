package softwarearchitecture.architecture.slices.before.mudanca;

import softwarearchitecture.architecture.slices.Reserva;
import softwarearchitecture.architecture.slices.before.mapper.ReservaMapper;
import softwarearchitecture.architecture.slices.before.repository.ReservaRepository;
import softwarearchitecture.architecture.slices.before.service.ReservaService;

import java.util.List;

/**
 * O pedido de mudança, feito onde a organização em camadas manda fazer: no service. "A ocupação passa a contar o
 * no-show": a reserva cancelada com menos de 24 horas segurou a sala, então conta. A ocupação lê {@code ativas},
 * então é ali que se muda, uma linha. Na vida real, é a mesma classe editada; aqui, uma subclasse, para as duas
 * versões conviverem na demo.
 */
public final class ReservaServiceComNoShow extends ReservaService {

    public ReservaServiceComNoShow(ReservaRepository repositorio, ReservaMapper mapper) {
        super(repositorio, mapper);
    }

    // <region mudanca-before>
    @Override
    protected List<Reserva> ativas(String sala) {
        return repositorio.daSala(sala).stream().filter(r -> !r.cancelada() || r.noShow()).toList();   // + no-show
    }
    // </region>
}
