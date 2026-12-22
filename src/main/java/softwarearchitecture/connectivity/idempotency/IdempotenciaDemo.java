package softwarearchitecture.connectivity.idempotency;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro;
import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro.Resolucao;
import softwarearchitecture.connectivity.idempotency.after.RegistroDeIdempotencia;
import softwarearchitecture.connectivity.idempotency.after.RequisicaoRecusada;
import softwarearchitecture.connectivity.idempotency.after.Resposta;
import softwarearchitecture.connectivity.idempotency.after.Resposta.Situacao;
import softwarearchitecture.connectivity.idempotency.after.ServicoDeTransferencias;
import softwarearchitecture.connectivity.idempotency.before.ConectorIngenuo;
import softwarearchitecture.connectivity.simulator.Falha;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.connectivity.simulator.TempoEsgotado;

import java.time.Duration;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Conectividade bancária: idempotência e resultado desconhecido com bancos que ajudam pouco.
 * Cenário: transferências de R$ 500,00 por três bancos, com timeouts programados e sorteados pela semente.
 */
public final class IdempotenciaDemo {

    private static final long SEMENTE = 12;
    private static final long VALOR = 50_000;
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneOffset.UTC);

    public static void main(String[] args) {
        cenario1TimeoutComoFalha();
        cenario2ClienteRepete();
        cenario3ConsultaCedoDemais();
        cenario4ChaveDoCliente();
        cenario5PoliticaPorBanco();
        cenario6FalhasSorteadas();
    }

    private static void cenario1TimeoutComoFalha() {
        Console.title("1. Antes: timeout tratado como falha, e o conector tenta de novo");
        for (String banco : List.of("Aurora", "Boreal")) {
            SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
            sim.programarFalhas(Falha.PERDE_RESPOSTA);
            String ref = new ConectorIngenuo(sim).transferir(banco, "conta-123", VALOR);
            Console.say("%-7s 1ª tentativa: o banco executou e a resposta se perdeu · 2ª: aceita → o banco executou %s %d vezes (%s)",
                    banco, ref, sim.execucoesDe(banco, ref), Console.brl(VALOR * sim.execucoesDe(banco, ref)));
        }
        Console.say("A Aurora deduplica pela chave de idempotência, mas o conector não mandou nenhuma.");
    }

    private static void cenario2ClienteRepete() {
        Console.title("2. Antes: o cliente repete o pedido, e cada chamada é uma transferência nova");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        ConectorIngenuo api = new ConectorIngenuo(sim);
        String primeira = api.transferir("Aurora", "conta-123", VALOR);
        Console.say("app → plataforma: transferir R$ 500,00 → %s aceita, mas a resposta se perde no 4G do cliente", primeira);
        String segunda = api.transferir("Aurora", "conta-123", VALOR);
        Console.say("app tenta de novo → %s aceita", segunda);
        Console.say("o banco executou %s %d vez e %s %d vez: o mesmo pedido saiu duas vezes, sem nenhuma falha de rede no banco",
                primeira, sim.execucoesDe("Aurora", primeira), segunda, sim.execucoesDe("Aurora", segunda));
    }

    private static void cenario3ConsultaCedoDemais() {
        Console.title("3. Antes, consultando: o \"não encontrei\" do Cerrado veio cedo demais");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        sim.programarFalhas(Falha.PERDE_RESPOSTA);
        String ref = new ConectorIngenuo(sim).transferirConsultando("Cerrado", "conta-123", VALOR);
        Console.say("envio sem resposta → consulta: não encontrada → reenvia → o banco executou %s %d vezes",
                ref, sim.execucoesDe("Cerrado", ref));
        Console.say("A consulta do Cerrado só enxerga uma transferência 30 s depois de executada.");
    }

    private static void cenario4ChaveDoCliente() {
        Console.title("4. Depois: a chave do cliente vira uma referência, uma vez só");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        ServicoDeTransferencias api = new ServicoDeTransferencias(new ConectorSeguro(sim));
        Resposta r1 = api.transferir("cli-7:a1b2", "Aurora", "conta-123", VALOR);
        Console.say("chave cli-7:a1b2, R$ 500,00 → %s %s", r1.referencia(), r1.situacao());
        Resposta r2 = api.transferir("cli-7:a1b2", "Aurora", "conta-123", VALOR);
        Console.say("a mesma chave e o mesmo pedido → %s %s, sem falar com o banco (execuções: %d)",
                r2.referencia(), r2.situacao(), sim.execucoesDe("Aurora", r1.referencia()));
        recusa(() -> api.transferir("cli-7:a1b2", "Aurora", "conta-123", 90_000), "a mesma chave com R$ 900,00");

        RegistroDeIdempotencia registro = api.registro();
        RegistroDeIdempotencia.Reserva primeira = registro.reservar("cli-7:c3d4", "Aurora|conta-9|50000");
        RegistroDeIdempotencia.Reserva segunda = registro.reservar("cli-7:c3d4", "Aurora|conta-9|50000");
        Console.say("duas requisições com a chave cli-7:c3d4 ao mesmo tempo → a primeira: %s · a segunda: %s → HTTP 409",
                nome(primeira), nome(segunda));
    }

    private static String nome(RegistroDeIdempotencia.Reserva r) {
        return switch (r) {
            case RegistroDeIdempotencia.Reserva.Nova n -> "Nova (" + n.referencia() + ")";
            case RegistroDeIdempotencia.Reserva.EmAndamento e -> "EmAndamento";
            case RegistroDeIdempotencia.Reserva.Repetida rep -> "Repetida";
            case RegistroDeIdempotencia.Reserva.ChaveReutilizada c -> "ChaveReutilizada";
        };
    }

    private static void recusa(Runnable chamada, String descricao) {
        try {
            chamada.run();
        } catch (RequisicaoRecusada e) {
            Console.say("%s → HTTP %d: %s", descricao, e.status(), e.getMessage());
        }
    }

    private static void cenario5PoliticaPorBanco() {
        Console.title("5. Depois: cada banco com a sua política para o resultado desconhecido");
        caso("Aurora", Falha.PERDE_RESPOSTA, "aceita chave: repete com a mesma chave");
        caso("Cerrado", Falha.PERDE_RESPOSTA, "consulta com atraso: espera a janela antes de acreditar");
        caso("Cerrado", Falha.PERDE_PEDIDO, "o pedido nem chegou: só reenvia depois da janela");
        caso("Boreal", Falha.PERDE_RESPOSTA, "sem chave e sem consulta: espera o arquivo");
    }

    private static void caso(String banco, Falha falha, String politica) {
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        sim.programarFalhas(falha);
        ServicoDeTransferencias api = new ServicoDeTransferencias(new ConectorSeguro(sim));
        Console.section(banco + " · " + falha + " · " + politica);
        Resposta r = api.transferir("cli-7:x", banco, "conta-123", VALOR);
        Console.say("%s  envio → %s %s", HORA.format(sim.relogio().agora()), r.referencia(), r.situacao());
        if (r.situacao() == Situacao.DESCONHECIDA) {
            Resposta repetida = api.transferir("cli-7:x", banco, "conta-123", VALOR);
            Console.say("%s  o cliente repete com a mesma chave → %s, nenhum envio novo", HORA.format(sim.relogio().agora()), repetida.situacao());
            for (int rodada = 0; rodada < 2; rodada++) {
                Map<String, Resolucao> res = api.resolverPendentes();
                Console.say("%s  resolvedor → %s", HORA.format(sim.relogio().agora()), res.getOrDefault(r.referencia(), null));
                sim.relogio().avancar(Duration.ofSeconds(30));
            }
            Console.say("resposta guardada na chave agora: %s", api.transferir("cli-7:x", banco, "conta-123", VALOR).situacao());
        }
        Console.say("o banco executou %s %d vez", r.referencia(), sim.execucoesDe(banco, r.referencia()));
    }

    private static void cenario6FalhasSorteadas() {
        Console.title("6. 30 transferências por banco, 30% de chance de timeout, semente " + SEMENTE);
        Console.say("%-8s | %-21s %-18s | %-21s %s", "banco", "antes: saiu 2+ vezes", "dinheiro a mais",
                "depois: saiu 2+ vezes", "depois: ainda desconhecidas");
        for (String banco : List.of("Aurora", "Boreal", "Cerrado")) {
            int[] antes = rodarAntes(banco);
            int[] depois = rodarDepois(banco);
            Console.say("%-8s | %-21d %-18s | %-21d %s", banco, antes[0], Console.brl(antes[1] * VALOR), depois[0],
                    depois[1] == 0 ? "0" : depois[1] + " (o banco executou " + depois[2] + " delas)");
        }
        Console.say("Antes, os três bancos empatam: a semente sorteia as mesmas falhas, e o conector ingênuo não usa");
        Console.say("nada que diferencie um banco do outro. Ele tenta 3 vezes sem chave, e o cliente repete se o app mostra falha.");
        Console.say("Depois: o cliente repete com a mesma chave, e o resolvedor roda 3 vezes, a cada 31 s.");
        Console.say("As desconhecidas do Boreal não são erro: são as que só o arquivo do dia seguinte resolve (exemplo 14).");
    }

    /** Devolve {pedidos que saíram 2+ vezes, execuções além da primeira}. */
    private static int[] rodarAntes(String banco) {
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        sim.sortearFalhas(0.3);
        ConectorIngenuo api = new ConectorIngenuo(sim);
        int duplicados = 0, aMais = 0;
        for (int i = 1; i <= 30; i++) {
            String destino = "conta-" + i;
            boolean ok = false;
            for (int tentativaDoCliente = 0; tentativaDoCliente < 2 && !ok; tentativaDoCliente++) {
                try {
                    api.transferir(banco, destino, VALOR);
                    ok = true;
                } catch (TempoEsgotado e) {
                    // o app mostra "falhou", e o cliente tenta de novo
                }
            }
            // cada tentativa ganhou uma referência nova: o pedido do cliente é identificado pelo destino
            long execucoes = sim.execucoes().stream().filter(e -> e.pedido().destino().equals(destino)).count();
            if (execucoes > 1) {
                duplicados++;
                aMais += (int) execucoes - 1;
            }
        }
        return new int[]{duplicados, aMais};
    }

    /** Devolve {pedidos que saíram 2+ vezes, ainda desconhecidas, quantas dessas o banco executou}. */
    private static int[] rodarDepois(String banco) {
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        sim.sortearFalhas(0.3);
        ServicoDeTransferencias api = new ServicoDeTransferencias(new ConectorSeguro(sim));
        List<Resposta> respostas = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            Resposta r = api.transferir("cli-7:" + i, banco, "conta-" + i, VALOR);
            if (r.situacao() == Situacao.DESCONHECIDA) {
                api.transferir("cli-7:" + i, banco, "conta-" + i, VALOR);           // o cliente repete: mesma resposta
            }
            respostas.add(r);
        }
        for (int rodada = 0; rodada < 3; rodada++) {
            sim.relogio().avancar(Duration.ofSeconds(31));
            api.resolverPendentes();
        }
        int duplicados = 0, desconhecidas = 0, executadas = 0;
        for (int i = 1; i <= 30; i++) {
            Resposta agora = api.transferir("cli-7:" + i, banco, "conta-" + i, VALOR);
            long execucoes = sim.execucoesDe(banco, agora.referencia());
            if (execucoes > 1) duplicados++;
            if (agora.situacao() == Situacao.DESCONHECIDA) {
                desconhecidas++;
                if (execucoes > 0) executadas++;
            }
        }
        return new int[]{duplicados, desconhecidas, executadas};
    }

    private IdempotenciaDemo() {
    }
}
