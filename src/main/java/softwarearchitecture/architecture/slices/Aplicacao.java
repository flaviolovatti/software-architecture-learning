package softwarearchitecture.architecture.slices;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

/** A API de reservas de sala, igual por fora nas duas organizações: as cinco funcionalidades. */
public interface Aplicacao {

    Resposta reservar(String sala, String pessoa, LocalDateTime inicio, int minutos);

    Resposta remarcar(long id, LocalDateTime novoInicio);

    Resposta cancelar(long id, LocalDateTime agora);

    /** As reservas do dia, em ordem: "09:00–10:00 Ana". */
    List<String> agenda(String sala, LocalDate dia);

    /** Horas ocupadas da sala no mês. */
    double ocupacao(String sala, YearMonth mes);
}
