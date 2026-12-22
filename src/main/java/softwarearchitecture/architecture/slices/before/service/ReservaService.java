package softwarearchitecture.architecture.slices.before.service;

import softwarearchitecture.architecture.slices.Reserva;
import softwarearchitecture.architecture.slices.before.dto.ReservaDto;
import softwarearchitecture.architecture.slices.before.mapper.ReservaMapper;
import softwarearchitecture.architecture.slices.before.repository.ReservaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

/**
 * Antes: o service da entidade. As cinco funcionalidades moram aqui, e reaproveitam o mesmo método para saber quais
 * reservas contam: {@link #ativas}. Reaproveitar parece economia, até o dia em que uma delas precisar que "ativa"
 * signifique outra coisa.
 */
public class ReservaService {

    protected final ReservaRepository repositorio;
    private final ReservaMapper mapper;

    public ReservaService(ReservaRepository repositorio, ReservaMapper mapper) {
        this.repositorio = repositorio;
        this.mapper = mapper;
    }

    // <region before>
    /** As reservas que contam: usado para conflito, agenda e ocupação. */
    protected List<Reserva> ativas(String sala) {
        return repositorio.daSala(sala).stream().filter(r -> !r.cancelada()).toList();
    }

    public ReservaDto reservar(String sala, String pessoa, LocalDateTime inicio, int minutos) {
        LocalDateTime fim = inicio.plusMinutes(minutos);
        validar(sala, inicio, fim, 0);
        Reserva r = new Reserva(repositorio.proximoId(), sala, pessoa, inicio, fim, null);
        repositorio.salvar(r);
        return mapper.paraDto(r);
    }

    public ReservaDto remarcar(long id, LocalDateTime novoInicio) {
        Reserva r = repositorio.buscar(id).remarcar(novoInicio);
        validar(r.sala(), r.inicio(), r.fim(), id);
        repositorio.salvar(r);
        return mapper.paraDto(r);
    }

    public ReservaDto cancelar(long id, LocalDateTime agora) {
        Reserva r = repositorio.buscar(id).cancelar(agora);
        repositorio.salvar(r);
        return mapper.paraDto(r);
    }

    public List<ReservaDto> agendaDoDia(String sala, LocalDate dia) {
        return mapper.paraDtos(ativas(sala).stream()
                .filter(r -> r.inicio().toLocalDate().equals(dia))
                .sorted(Comparator.comparing(Reserva::inicio)).toList());
    }

    public double ocupacaoDoMes(String sala, YearMonth mes) {
        return ativas(sala).stream().filter(r -> YearMonth.from(r.inicio()).equals(mes)).mapToDouble(Reserva::horas).sum();
    }

    private void validar(String sala, LocalDateTime inicio, LocalDateTime fim, long ignorar) {
        String recusa = Reserva.validar(inicio, fim);
        if (recusa != null) {
            throw new IllegalArgumentException(recusa);
        }
        for (Reserva outra : ativas(sala)) {
            if (outra.id() != ignorar && outra.conflitaCom(inicio, fim)) {
                throw new IllegalArgumentException("sala ocupada por " + outra.pessoa());
            }
        }
    }
    // </region>
}
