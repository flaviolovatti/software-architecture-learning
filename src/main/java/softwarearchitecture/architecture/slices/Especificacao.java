package softwarearchitecture.architecture.slices;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Os testes das cinco funcionalidades, escritos contra a API: valem para as duas organizações. Cada teste recebe uma
 * aplicação nova, com o banco vazio.
 */
public final class Especificacao {

    public record Teste(String funcionalidade, String nome, Predicate<Aplicacao> verifica) {
    }

    public record Resultado(Teste teste, boolean passou) {
    }

    private static final LocalDate DIA = LocalDate.of(2027, 1, 11);
    private static final String SALA = "Azul";

    private static LocalDateTime as(int hora, int minuto) {
        return DIA.atTime(hora, minuto);
    }

    public static final List<Teste> TESTES = List.of(
            new Teste("reservar", "reserva uma sala livre", a -> a.reservar(SALA, "Ana", as(9, 0), 60).aceita()),
            new Teste("reservar", "recusa um horário ocupado", a -> {
                a.reservar(SALA, "Ana", as(9, 0), 60);
                return !a.reservar(SALA, "Bia", as(9, 30), 30).aceita();
            }),
            new Teste("reservar", "recusa fora do horário comercial", a -> !a.reservar(SALA, "Ana", as(19, 30), 60).aceita()),
            new Teste("reservar", "cancelada em cima da hora, a sala fica livre", a -> {
                long ana = a.reservar(SALA, "Ana", as(9, 0), 60).id();
                a.cancelar(ana, as(8, 0));
                return a.reservar(SALA, "Bia", as(9, 0), 60).aceita();
            }),
            new Teste("remarcar", "remarca para um horário livre", a -> {
                long ana = a.reservar(SALA, "Ana", as(9, 0), 60).id();
                return a.remarcar(ana, as(14, 0)).aceita() && a.agenda(SALA, DIA).equals(List.of("14:00–15:00 Ana"));
            }),
            new Teste("remarcar", "recusa remarcar para um horário ocupado", a -> {
                long ana = a.reservar(SALA, "Ana", as(9, 0), 60).id();
                a.reservar(SALA, "Bia", as(11, 0), 60);
                return !a.remarcar(ana, as(11, 0)).aceita();
            }),
            new Teste("cancelar", "cancelada com antecedência, a sala fica livre", a -> {
                long ana = a.reservar(SALA, "Ana", as(9, 0), 60).id();
                a.cancelar(ana, as(9, 0).minusDays(2));
                return a.reservar(SALA, "Bia", as(9, 0), 60).aceita();
            }),
            new Teste("agenda", "mostra o dia em ordem de horário", a -> {
                a.reservar(SALA, "Bia", as(11, 0), 60);
                a.reservar(SALA, "Ana", as(9, 0), 60);
                return a.agenda(SALA, DIA).equals(List.of("09:00–10:00 Ana", "11:00–12:00 Bia"));
            }),
            new Teste("agenda", "não mostra reserva cancelada", a -> {
                long ana = a.reservar(SALA, "Ana", as(9, 0), 60).id();
                a.reservar(SALA, "Bia", as(11, 0), 60);
                a.cancelar(ana, as(8, 0));
                return a.agenda(SALA, DIA).equals(List.of("11:00–12:00 Bia"));
            }),
            new Teste("ocupação", "soma as horas do mês", a -> {
                a.reservar(SALA, "Ana", as(9, 0), 60);
                a.reservar(SALA, "Bia", as(14, 0), 90);
                a.reservar(SALA, "Caio", as(9, 0).plusMonths(1), 60);
                return a.ocupacao(SALA, YearMonth.from(DIA)) == 2.5;
            }),
            new Teste("ocupação", "cancelada com antecedência não conta", a -> {
                long ana = a.reservar(SALA, "Ana", as(9, 0), 60).id();
                a.cancelar(ana, as(9, 0).minusDays(2));
                return a.ocupacao(SALA, YearMonth.from(DIA)) == 0;
            }));

    /** O teste novo, que vem com o pedido de mudança. */
    public static final Teste NO_SHOW = new Teste("ocupação", "no-show conta na ocupação", a -> {
        long ana = a.reservar(SALA, "Ana", as(9, 0), 60).id();
        a.cancelar(ana, as(8, 0));
        a.reservar(SALA, "Bia", as(14, 0), 30);
        return a.ocupacao(SALA, YearMonth.from(DIA)) == 1.5;
    });

    private Especificacao() {
    }

    public static List<Resultado> rodar(List<Teste> testes, Supplier<Aplicacao> nova) {
        return testes.stream().map(t -> {
            boolean passou;
            try {
                passou = t.verifica().test(nova.get());
            } catch (RuntimeException e) {
                passou = false;
            }
            return new Resultado(t, passou);
        }).toList();
    }
}
