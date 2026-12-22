package softwarearchitecture.architecture.slices.before.controller;

import softwarearchitecture.architecture.slices.Aplicacao;
import softwarearchitecture.architecture.slices.Resposta;
import softwarearchitecture.architecture.slices.before.dto.ReservaDto;
import softwarearchitecture.architecture.slices.before.service.ReservaService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Supplier;

/** O controller da entidade: as cinco rotas, todas delegando ao mesmo service. */
public final class ReservaController implements Aplicacao {

    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    @Override
    public Resposta reservar(String sala, String pessoa, LocalDateTime inicio, int minutos) {
        return responder(() -> service.reservar(sala, pessoa, inicio, minutos));
    }

    @Override
    public Resposta remarcar(long id, LocalDateTime novoInicio) {
        return responder(() -> service.remarcar(id, novoInicio));
    }

    @Override
    public Resposta cancelar(long id, LocalDateTime agora) {
        return responder(() -> service.cancelar(id, agora));
    }

    @Override
    public List<String> agenda(String sala, LocalDate dia) {
        return service.agendaDoDia(sala, dia).stream()
                .map(d -> String.format("%s–%s %s", d.inicio().toLocalTime(), d.fim().toLocalTime(), d.pessoa())).toList();
    }

    @Override
    public double ocupacao(String sala, YearMonth mes) {
        return service.ocupacaoDoMes(sala, mes);
    }

    private static Resposta responder(Supplier<ReservaDto> acao) {
        try {
            return Resposta.ok(acao.get().id());
        } catch (IllegalArgumentException e) {
            return Resposta.recusada(e.getMessage());
        }
    }
}
