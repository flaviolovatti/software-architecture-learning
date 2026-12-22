package softwarearchitecture.connectivity.webhooks;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.simulator.Endpoint;
import softwarearchitecture.connectivity.simulator.Relogio;
import softwarearchitecture.connectivity.simulator.RequisicaoHttp;
import softwarearchitecture.connectivity.simulator.RespostaHttp;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.connectivity.simulator.WebhooksDoBanco;
import softwarearchitecture.connectivity.webhooks.after.Assinatura;
import softwarearchitecture.connectivity.webhooks.after.EndpointSeguro;
import softwarearchitecture.connectivity.webhooks.after.FilaDeEntregas;
import softwarearchitecture.connectivity.webhooks.after.Inbox;
import softwarearchitecture.connectivity.webhooks.after.ProcessadorDaInbox;
import softwarearchitecture.connectivity.webhooks.before.AvisoIngenuo;
import softwarearchitecture.connectivity.webhooks.before.EndpointIngenuo;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Conectividade bancária: webhooks confiáveis nos dois sentidos.
 * Entrada: o banco notifica créditos recebidos nas contas das lojas. Saída: a plataforma avisa cada loja.
 */
public final class WebhooksDemo {

    private static final long SEMENTE = 13;
    private static final String SEGREDO_DO_BANCO = "segredo-aurora";
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneOffset.UTC);

    public static void main(String[] args) {
        cenario1TudoNaRequisicao();
        cenario2SemAssinatura();
        cenario3Assinatura();
        cenario4Inbox();
        cenario5EntregaAsLojas();
        cenario6DuplicacoesSorteadas();
    }

    private static void cenario1TudoNaRequisicao() {
        Console.title("1. Antes: o endpoint credita e avisa a loja dentro da requisição do banco");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Relogio relogio = sim.relogio();
        LojaSimulada loja2 = LojaSimulada.penduradaAte("loja-2", relogio, relogio.agora().plus(Duration.ofHours(1)));
        AvisoIngenuo aviso = new AvisoIngenuo(Map.of("loja-2", loja2));
        Contas contas = new Contas();
        Credito c = new Credito("evt-1", "loja-2", 12_000);
        int enviadas = sim.webhooks("Aurora", SEGREDO_DO_BANCO).entregar(c.id(), c.corpo(), new EndpointIngenuo(contas, aviso));
        Console.say("crédito de %s para a loja-2, que está fora do ar (cada aviso espera 10 s)", Console.brl(c.centavos()));
        Console.say("o endpoint leva 31 s para responder; o banco desiste aos 5 s e manda de novo → %d requisições", enviadas);
        Console.say("saldo da loja-2: %s (%d créditos)  ·  avisos descartados: %d  ·  avisos que a loja recebeu: %d",
                Console.brl(contas.saldo("loja-2")), contas.saldo("loja-2") / c.centavos(), aviso.descartados(), loja2.recebidos().size());
        Console.say("Uma loja fora do ar fez o banco reenviar, e cada reenvio creditou de novo.");
    }

    private static void cenario2SemAssinatura() {
        Console.title("2. Antes: sem verificar a assinatura, qualquer um que alcance o endpoint credita");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        LojaSimulada loja1 = LojaSimulada.noAr("loja-1", sim.relogio());
        Contas contas = new Contas();
        EndpointIngenuo endpoint = new EndpointIngenuo(contas, new AvisoIngenuo(Map.of("loja-1", loja1)));
        Credito forjado = new Credito("evt-x", "loja-1", 999_900);
        RespostaHttp r = endpoint.receber(new RequisicaoHttp(Map.of("X-Evento", "evt-x"), forjado.corpo()));
        Console.say("requisição forjada, sem assinatura, de %s → HTTP %d, saldo da loja-1: %s",
                Console.brl(forjado.centavos()), r.status(), Console.brl(contas.saldo("loja-1")));
        Credito legitimo = new Credito("evt-2", "loja-1", 12_000);
        RequisicaoHttp capturada = sim.webhooks("Aurora", SEGREDO_DO_BANCO).assinar(legitimo.id(), legitimo.corpo());
        endpoint.receber(capturada);
        sim.relogio().avancar(Duration.ofDays(1));
        endpoint.receber(capturada);
        Console.say("um crédito legítimo de R$ 120,00, capturado e reenviado no dia seguinte → creditado duas vezes, saldo: %s",
                Console.brl(contas.saldo("loja-1")));
    }

    private static void cenario3Assinatura() {
        Console.title("3. Depois: assinatura sobre timestamp e corpo, com janela de 5 minutos");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        WebhooksDoBanco banco = sim.webhooks("Aurora", SEGREDO_DO_BANCO);
        Assinatura assinatura = new Assinatura(List.of(SEGREDO_DO_BANCO));
        Credito c = new Credito("evt-3", "loja-1", 12_000);
        RequisicaoHttp legitima = banco.assinar(c.id(), c.corpo());
        Instant agora = sim.relogio().agora();
        mostrar("legítima, agora", assinatura.valida(legitima, agora));
        String alterado = c.corpo().replace("12000", "1200000");
        mostrar("corpo alterado para R$ 12.000,00", assinatura.valida(new RequisicaoHttp(legitima.cabecalhos(), alterado), agora));
        mostrar("a mesma requisição, 1 dia depois", assinatura.valida(legitima, agora.plus(Duration.ofDays(1))));
        mostrar("sem cabeçalho de assinatura", assinatura.valida(new RequisicaoHttp(Map.of(), c.corpo()), agora));
        mostrar("assinada com outro segredo", assinatura.valida(sim.webhooks("Aurora", "chute").assinar(c.id(), c.corpo()), agora));

        Console.section("rotação: o banco passa a assinar com um segredo novo");
        Assinatura durante = new Assinatura(List.of("segredo-aurora-2027", SEGREDO_DO_BANCO));
        RequisicaoHttp nova = sim.webhooks("Aurora", "segredo-aurora-2027").assinar(c.id(), c.corpo());
        mostrar("com o segredo novo, enquanto os dois valem", durante.valida(nova, agora));
        mostrar("com o antigo, enquanto os dois valem", durante.valida(legitima, agora));
        mostrar("com o antigo, depois da troca", new Assinatura(List.of("segredo-aurora-2027")).valida(legitima, agora));
    }

    private static void mostrar(String caso, boolean valida) {
        Console.say("%-44s → %s", caso, valida ? "aceita" : "recusada (401)");
    }

    private static void cenario4Inbox() {
        Console.title("4. Depois: inbox — responde em milissegundos e processa uma vez");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Relogio relogio = sim.relogio();
        LojaSimulada loja2 = LojaSimulada.penduradaAte("loja-2", relogio, relogio.agora().plus(Duration.ofHours(1)));
        Plataforma p = new Plataforma(sim, Map.of("loja-2", loja2));
        WebhooksDoBanco banco = sim.webhooks("Aurora", SEGREDO_DO_BANCO);
        banco.sortearDuplicacoes(1.0);                                  // o banco vai mandar a mesma notificação duas vezes
        Credito c = new Credito("evt-1", "loja-2", 12_000);
        int enviadas = banco.entregar(c.id(), c.corpo(), p.endpoint);
        Console.say("o mesmo crédito, com a loja-2 fora do ar como no cenário 1: o banco mandou %d requisições (uma duplicada)", enviadas);
        Console.say("eventos na inbox: %d  ·  processados agora: %d  ·  numa segunda rodada: %d",
                p.inbox.tamanho(), p.processador.processarPendentes(), p.processador.processarPendentes());
        Console.say("saldo da loja-2: %s  ·  aviso para a loja-2 esperando na fila de entregas: %d",
                Console.brl(p.contas.saldo("loja-2")), p.entregas.pendentes());
        Console.say("A loja fora do ar não chega à requisição do banco: ela só atrasa o próprio aviso.");
    }

    private static void cenario5EntregaAsLojas() {
        Console.title("5. Depois: entrega às lojas com backoff, isolamento e fila de mortas");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Relogio relogio = sim.relogio();
        Instant inicio = relogio.agora();
        Map<String, Endpoint> lojas = new LinkedHashMap<>();
        lojas.put("loja-1", LojaSimulada.noAr("loja-1", relogio));
        lojas.put("loja-2", LojaSimulada.foraDoArAte("loja-2", relogio, inicio.plus(Duration.ofMinutes(3))));
        lojas.put("loja-3", LojaSimulada.penduradaAte("loja-3", relogio, inicio.plus(Duration.ofMinutes(30))));
        Plataforma p = new Plataforma(sim, lojas);
        Console.say("loja-1 no ar · loja-2 responde 503 até %s · loja-3 não responde até %s",
                HORA.format(inicio.plus(Duration.ofMinutes(3))), HORA.format(inicio.plus(Duration.ofMinutes(30))));
        for (String loja : lojas.keySet()) {
            p.entregas.agendar(loja, "evt-" + loja.substring(5), new Credito("evt-" + loja.substring(5), loja, 12_000).corpo());
        }
        while (relogio.agora().isBefore(inicio.plus(Duration.ofMinutes(25)))) {
            p.entregas.rodar();
            relogio.avancar(Duration.ofSeconds(10));
        }
        List<FilaDeEntregas.Tentativa> ate25 = p.entregas.historico();
        ate25.forEach(WebhooksDemo::mostrar);
        relogio.avancar(Duration.ofMinutes(6));
        Console.say("%s  a loja-3 corrigiu o endpoint; alguém reprocessa as mortas dela: %d",
                HORA.format(relogio.agora()), p.entregas.reprocessarMortas("loja-3"));
        p.entregas.rodar();
        p.entregas.historico().subList(ate25.size(), p.entregas.historico().size()).forEach(WebhooksDemo::mostrar);
        Console.say("As esperas dobram e metade delas é sorteada pela semente: muitas lojas voltando juntas não recebem tudo no mesmo segundo.");
    }

    private static void mostrar(FilaDeEntregas.Tentativa t) {
        Console.say("%s  %s %s tentativa %d → %s", HORA.format(t.quando()), t.loja(), t.idEvento(), t.numero(), t.resultado());
    }

    private static void cenario6DuplicacoesSorteadas() {
        Console.title("6. 40 créditos, o banco duplica 25% das notificações, semente " + SEMENTE);
        long esperado = 0;
        for (int i = 1; i <= 40; i++) esperado += valor(i);

        SimuladorDeBancos simA = new SimuladorDeBancos(SEMENTE);
        WebhooksDoBanco bancoA = simA.webhooks("Aurora", SEGREDO_DO_BANCO);
        bancoA.sortearDuplicacoes(0.25);
        LojaSimulada lojaA = LojaSimulada.noAr("loja-1", simA.relogio());
        Contas contasA = new Contas();
        EndpointIngenuo antes = new EndpointIngenuo(contasA, new AvisoIngenuo(Map.of("loja-1", lojaA)));
        int requisicoesA = 0;
        for (int i = 1; i <= 40; i++) requisicoesA += bancoA.entregar("evt-" + i, new Credito("evt-" + i, "loja-1", valor(i)).corpo(), antes);

        SimuladorDeBancos simD = new SimuladorDeBancos(SEMENTE);
        WebhooksDoBanco bancoD = simD.webhooks("Aurora", SEGREDO_DO_BANCO);
        bancoD.sortearDuplicacoes(0.25);
        LojaSimulada lojaD = LojaSimulada.noAr("loja-1", simD.relogio());
        Plataforma depois = new Plataforma(simD, Map.of("loja-1", lojaD));
        int requisicoesD = 0;
        for (int i = 1; i <= 40; i++) {
            requisicoesD += bancoD.entregar("evt-" + i, new Credito("evt-" + i, "loja-1", valor(i)).corpo(), depois.endpoint);
            depois.processador.processarPendentes();
            depois.entregas.rodar();
        }
        Console.say("esperado na conta da loja-1: %s", Console.brl(esperado));
        Console.say("antes:  %d requisições do banco → creditado %s, a loja recebeu %d avisos para 40 eventos",
                requisicoesA, Console.brl(contasA.saldo("loja-1")), lojaA.recebidos().size());
        Console.say("depois: %d requisições do banco → creditado %s, a loja recebeu %d avisos para 40 eventos",
                requisicoesD, Console.brl(depois.contas.saldo("loja-1")), lojaD.recebidos().size());
        Console.say("A mesma semente sorteia as mesmas duplicações para os dois lados.");
    }

    private static long valor(int i) {
        return 1_000L * (i % 7 + 1);
    }

    /** As peças da versão depois, ligadas como num deploy: endpoint e inbox, processador e fila de entregas. */
    private static final class Plataforma {
        final Contas contas = new Contas();
        final Inbox inbox = new Inbox();
        final EndpointSeguro endpoint;
        final FilaDeEntregas entregas;
        final ProcessadorDaInbox processador;

        Plataforma(SimuladorDeBancos sim, Map<String, ? extends Endpoint> lojas) {
            Map<String, String> segredos = new LinkedHashMap<>();
            lojas.keySet().forEach(l -> segredos.put(l, "segredo-" + l));
            endpoint = new EndpointSeguro(new Assinatura(List.of(SEGREDO_DO_BANCO)), inbox, sim.relogio());
            entregas = new FilaDeEntregas(sim.relogio(), sim::sortearAte, Map.copyOf(lojas), segredos);
            processador = new ProcessadorDaInbox(inbox, contas, entregas);
        }
    }

    private WebhooksDemo() {
    }
}
