package softwarearchitecture.architecture.clean;

import softwarearchitecture.architecture.clean.after.RegraDeDependencia;
import softwarearchitecture.architecture.clean.after.adapters.LinhasDeTabela;
import softwarearchitecture.architecture.clean.after.adapters.MemoriaReservas;
import softwarearchitecture.architecture.clean.after.adapters.NotificadorEmail;
import softwarearchitecture.architecture.clean.after.adapters.ReservaHttp;
import softwarearchitecture.architecture.clean.after.domain.Reserva;
import softwarearchitecture.architecture.clean.after.usecase.ReservarSala;
import softwarearchitecture.architecture.clean.after.violacao.ReservarSalaApressado;
import softwarearchitecture.architecture.clean.before.ReservaLegada;
import softwarearchitecture.common.Console;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Clean Architecture: a regra de dependência.
 * Cenário: reserva de salas de reunião. Quatro cenários: o mesmo comportamento por fora, o teste sem infraestrutura,
 * a troca de armazenamento e a verificação automática da regra de dependência.
 */
public final class CleanArchitectureDemo {

    private static final String[] PEDIDOS = {
            "sala=A;pessoa=Ana;inicio=2026-03-10T09:00;min=60",   // ok
            "sala=A;pessoa=Bruno;inicio=2026-03-10T09:30;min=30", // conflito
            "sala=A;pessoa=Carla;inicio=2026-03-10T17:30;min=60", // fora do horário
            "sala=A;pessoa=Davi;inicio=2026-03-10T10:00;min=5",   // duração
            "isto não é um pedido"                                // corpo inválido
    };

    public static void main(String[] args) {
        cenario1MesmoComportamento();
        cenario2TesteSemInfra();
        cenario3TrocaDeArmazenamento();
        cenario4RegraDeDependencia();
    }

    private static void cenario1MesmoComportamento() {
        Console.title("1. Mesmo pedido, mesma resposta: o que muda é onde cada coisa mora");
        ReservaLegada legada = new ReservaLegada();
        ReservaHttp limpa = new ReservaHttp(new ReservarSala(new MemoriaReservas(), new NotificadorEmail()));
        for (String pedido : PEDIDOS) {
            String a = legada.post(pedido), b = limpa.post(pedido);
            Console.say("%-52s legada=%-42s limpa=%-42s %s", pedido.length() > 50 ? pedido.substring(0, 49) + "…" : pedido, a, b, a.equals(b) ? "=" : "≠");
        }
        Console.say("e-mails da versão legada: %s", legada.emailsEnviados);
    }

    private static void cenario2TesteSemInfra() {
        Console.title("2. O caso de uso testado sozinho: sem HTTP, sem banco, sem e-mail de verdade");
        MemoriaReservas reservas = new MemoriaReservas();
        NotificadorEmail email = new NotificadorEmail();
        ReservarSala caso = new ReservarSala(reservas, email);
        LocalDateTime nove = LocalDateTime.parse("2026-03-10T09:00");

        caso.executar(new ReservarSala.Pedido("B", "Eva", nove, 60));
        Console.say("reserva salva: %s", reservas.daSala("B").size() == 1);
        Console.say("e-mail pedido ao notificador: %s", email.enviados);
        try {
            caso.executar(new ReservarSala.Pedido("B", "Fábio", nove.plusMinutes(15), 30));
        } catch (ReservarSala.SalaOcupada e) {
            Console.say("conflito detectado pela regra: %s", e.getMessage());
        }
        Console.say("nada novo foi salvo nem enviado: %s", reservas.daSala("B").size() == 1 && email.enviados.size() == 1);
    }

    private static void cenario3TrocaDeArmazenamento() {
        Console.title("3. Trocar o armazenamento sem tocar no domínio nem no caso de uso");
        for (ReservarSala.Reservas reservas : List.of(new MemoriaReservas(), new LinhasDeTabela())) {
            ReservaHttp http = new ReservaHttp(new ReservarSala(reservas, new NotificadorEmail()));
            String r1 = http.post(PEDIDOS[0]);
            String r2 = http.post(PEDIDOS[1]);
            Console.say("%-14s → %s | %s", reservas.getClass().getSimpleName(), r1, r2);
        }
    }

    private static void cenario4RegraDeDependencia() {
        Console.title("4. A regra de dependência verificada por código");
        String fora = "softwarearchitecture.architecture.clean.after.adapters";
        List<String> limpas = RegraDeDependencia.violacoes(fora, Reserva.class, ReservarSala.class);
        Console.say("domínio e caso de uso → adaptadores: %s", limpas.isEmpty() ? "nenhuma dependência, regra respeitada" : limpas);
        List<String> sujas = RegraDeDependencia.violacoes(fora, ReservarSalaApressado.class);
        Console.say("ReservarSalaApressado → adaptadores: %s", sujas);
    }

    private CleanArchitectureDemo() {
    }
}
