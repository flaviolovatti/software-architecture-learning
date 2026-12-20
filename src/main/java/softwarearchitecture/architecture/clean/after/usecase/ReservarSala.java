package softwarearchitecture.architecture.clean.after.usecase;

import softwarearchitecture.architecture.clean.after.domain.RegraViolada;
import softwarearchitecture.architecture.clean.after.domain.Reserva;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

// <region usecase>
/** Caso de uso: orquestra o domínio e fala com o mundo de fora só por portas que ele mesmo define. */
public final class ReservarSala {

    /** Porta de saída: quem guarda as reservas. O caso de uso define a forma, a infraestrutura obedece. */
    public interface Reservas {
        List<Reserva> daSala(String sala);

        void salvar(Reserva reserva);
    }

    /** Porta de saída: quem avisa a pessoa. */
    public interface Notificador {
        void reservaConfirmada(Reserva reserva);
    }

    public record Pedido(String sala, String pessoa, LocalDateTime inicio, int minutos) {
    }

    private final Reservas reservas;
    private final Notificador notificador;

    public ReservarSala(Reservas reservas, Notificador notificador) {
        this.reservas = reservas;
        this.notificador = notificador;
    }

    public Reserva executar(Pedido pedido) {
        Reserva nova = new Reserva(pedido.sala(), pedido.pessoa(), pedido.inicio(), Duration.ofMinutes(pedido.minutos()));
        for (Reserva existente : reservas.daSala(pedido.sala())) {
            if (existente.conflitaCom(nova)) throw new SalaOcupada(existente);
        }
        reservas.salvar(nova);
        notificador.reservaConfirmada(nova);
        return nova;
    }

    /** Erro do caso de uso: carrega o que o chamador precisa para decidir como mostrar. */
    public static final class SalaOcupada extends RegraViolada {
        public SalaOcupada(Reserva existente) {
            super("sala ocupada por " + existente.pessoa() + " até " + existente.fim().toLocalTime());
        }
    }
}
// </region>
