package softwarearchitecture.connectivity.reconciliation;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.reconciliation.after.Conciliador;
import softwarearchitecture.connectivity.reconciliation.after.ContratoDeLiquidacao;
import softwarearchitecture.connectivity.reconciliation.after.Livro;
import softwarearchitecture.connectivity.reconciliation.after.Resultado;
import softwarearchitecture.connectivity.reconciliation.after.Transferencia;
import softwarearchitecture.connectivity.reconciliation.before.ConciliacaoPorTotal;
import softwarearchitecture.connectivity.reconciliation.before.LivroSimples;
import softwarearchitecture.connectivity.simulator.ExtratosDoBanco;
import softwarearchitecture.connectivity.simulator.Falha;
import softwarearchitecture.connectivity.simulator.LinhaDoExtrato;
import softwarearchitecture.connectivity.simulator.Operacao;
import softwarearchitecture.connectivity.simulator.PedidoDeTransferencia;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.connectivity.simulator.TempoEsgotado;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static softwarearchitecture.connectivity.simulator.Operacao.CONVENCIONAL;
import static softwarearchitecture.connectivity.simulator.Operacao.INSTANTANEA;

/**
 * Conectividade bancária: conciliação com o extrato de liquidação do Boreal, com a TED que liquida no dia útil
 * seguinte, tarifas e devoluções, e um livro em que cada transferência é pendente até o banco confirmar.
 */
public final class ConciliacaoDemo {

    private static final long SEMENTE = 15;
    private static final long SALDO_INICIAL = 500_000;
    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM");

    public static void main(String[] args) {
        cenario1PendenteEfetivado();
        cenarios2e3TotalContraItemAItem();
        cenario4DevolucaoETarifa();
        cenario5ResultadoDesconhecido();
        cenario6UmMes();
    }

    private static void cenario1PendenteEfetivado() {
        Console.title("1. Pendente × efetivado: o saldo que o banco confirmou e o que está a caminho");
        Mundo m = new Mundo();
        m.enviar("cli-1", 30_000, INSTANTANEA, LocalTime.of(12, 30));
        m.mostrar("12:30  T-001 Pix de R$ 300,00", "cli-1");
        m.enviar("cli-1", 120_000, CONVENCIONAL, LocalTime.of(17, 10));
        m.mostrar("17:10  T-002 TED de R$ 1.200,00 (após o corte)", "cli-1");
        for (int i = 0; i < 2; i++) {
            Fechamento f = m.fechar();
            Console.say("conciliação de %s: %s", f.dia().format(DIA), f.depois().resumo());
            m.mostrar("       saldo de cli-1", "cli-1");
        }
        Console.say("Antes, o saldo é final no envio. Depois, a TED fica pendente até o extrato de 03/03 confirmá-la.");
    }

    private static void cenarios2e3TotalContraItemAItem() {
        Mundo m = new Mundo();
        m.sim.programarFalhas(Falha.NENHUMA, Falha.NENHUMA, Falha.PERDE_RESPOSTA, Falha.NENHUMA, Falha.PERDE_PEDIDO, Falha.PERDE_PEDIDO);
        List<Fechamento> dias = new ArrayList<>();
        m.enviar("cli-1", 120_000, CONVENCIONAL, LocalTime.of(17, 10));
        dias.add(m.fechar());
        m.enviar("cli-2", 45_000, INSTANTANEA, LocalTime.of(10, 0));
        dias.add(m.fechar());
        m.enviar("cli-3", 30_000, INSTANTANEA, LocalTime.of(10, 0));
        m.enviar("cli-4", 30_000, INSTANTANEA, LocalTime.of(11, 0));
        dias.add(m.fechar());

        Console.title("2. Antes: conciliar pelo total do dia");
        Console.say("02/03  TED de R$ 1.200,00 às 17:10, que liquida em 03/03");
        Console.say("03/03  Pix de R$ 450,00");
        Console.say("04/03  T-003 Pix de R$ 300,00: a resposta se perde, a plataforma repete, o banco executa duas vezes");
        Console.say("       T-004 Pix de R$ 300,00: o pedido se perde duas vezes, o banco não executa");
        System.out.println();
        for (Fechamento f : dias) {
            Console.say("conciliação de %s: %s", f.dia().format(DIA), f.antes());
        }
        Console.say("cli-4 debitado em R$ 300,00 por uma transferência que não existiu; o banco pagou T-003 duas vezes.");
        Console.say("Os dois primeiros alarmes eram só o D+1 da TED, e o terceiro dia \"bateu\" com dois erros que se anulam.");

        Console.title("3. Depois: item a item, pela referência, com a janela do contrato");
        for (Fechamento f : dias) {
            Console.say("conciliação de %s: %s", f.dia().format(DIA), f.depois().resumo());
            f.depois().quebras().forEach(q -> Console.say("       %s", q));
        }
        Console.say("A TED de 02/03 não é quebra: está no prazo. Os erros de 04/03 aparecem com nome, valor e o que fazer.");
    }

    private static void cenario4DevolucaoETarifa() {
        Console.title("4. Devolução e tarifa: o que se resolve sozinho, e o que foge do contrato");
        Mundo m = new Mundo();
        m.extratos.devolver("T-001");
        m.extratos.cobrarTarifa("T-002", 1_200);
        m.enviar("cli-1", 80_000, CONVENCIONAL, LocalTime.of(13, 0));
        m.enviar("cli-2", 50_000, CONVENCIONAL, LocalTime.of(14, 0));
        Console.say("13:00  T-001 TED de R$ 800,00 de cli-1, que o banco de destino vai devolver");
        Console.say("14:00  T-002 TED de R$ 500,00 de cli-2, com tarifa de R$ 12,00 em vez de R$ 8,50");
        for (int i = 0; i < 2; i++) {
            Fechamento f = m.fechar();
            Console.say("conciliação de %s", f.dia().format(DIA));
            Console.say("       antes:  %s", f.antes());
            Console.say("       depois: %s", f.depois().resumo());
            f.depois().quebras().forEach(q -> Console.say("               %s", q));
        }
        m.mostrar("saldo de cli-1", "cli-1");
        Console.say("tarifas lançadas pelo depois: %s; a de R$ 12,00 espera alguém decidir. O antes não vê tarifa nem devolução.",
                Console.brl(m.livro.tarifasPagas()));
    }

    private static void cenario5ResultadoDesconhecido() {
        Console.title("5. O resultado desconhecido do exemplo 12, resolvido pelo extrato");
        Mundo m = new Mundo();
        m.repeteNoTimeout = false;
        m.sim.programarFalhas(Falha.PERDE_RESPOSTA, Falha.PERDE_PEDIDO);
        m.enviar("cli-1", 70_000, INSTANTANEA, LocalTime.of(13, 0));
        m.enviar("cli-2", 25_000, INSTANTANEA, LocalTime.of(13, 5));
        Console.say("13:00  T-001 Pix de R$ 700,00 de cli-1: timeout, e o Boreal não tem consulta (o banco executou)");
        Console.say("13:05  T-002 Pix de R$ 250,00 de cli-2: timeout (o pedido se perdeu, o banco não executou)");
        Console.say("       a plataforma não repete: as duas ficam pendentes, como manda o exemplo 12 para o Boreal");
        Fechamento f = m.fechar();
        Console.say("conciliação de %s", f.dia().format(DIA));
        Console.say("       antes:  %s", f.antes());
        Console.say("       depois: %s", f.depois().resumo());
        f.depois().quebras().forEach(q -> Console.say("               %s", q));
        m.livro.estornar("T-002", "o banco confirmou que não recebeu");
        Console.say("o time confirma com o banco e estorna T-002 no livro");
        m.mostrar("saldo de cli-1", "cli-1");
        m.mostrar("saldo de cli-2", "cli-2");
        Console.say("O extrato fecha o que o timeout deixou em aberto. Sem ele, T-002 seria um débito sem transferência.");
    }

    private static void cenario6UmMes() {
        Console.title("6. Um mês de transferências no Boreal: falhas, repetições e devoluções sorteadas pela semente " + SEMENTE);
        Mundo m = new Mundo();
        m.sim.sortearFalhas(0.10);
        m.extratos.devolverComChance(0.03);
        m.sim.relogio().avancar(Duration.ofHours(21));                     // começa na terça, 03/03, às 09:00
        List<Fechamento> dias = new ArrayList<>();
        Map<String, Transferencia> enviadas = new LinkedHashMap<>();
        while (dias.size() < 20) {
            int n = 8 + (int) m.sim.sortearAte(6);
            List<Integer> minutos = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                minutos.add(9 * 60 + (int) m.sim.sortearAte(10 * 60 - 1));
            }
            minutos.sort(null);
            for (int minuto : minutos) {
                String cliente = "cli-" + (1 + m.sim.sortearAte(4));
                long centavos = 100 * (50 + m.sim.sortearAte(1_950));
                Operacao op = m.sim.sortear(0.55) ? INSTANTANEA : CONVENCIONAL;
                Transferencia t = m.enviar(cliente, centavos, op, LocalTime.of(minuto / 60, minuto % 60));
                enviadas.put(t.referencia(), t);
            }
            dias.add(m.fechar());
        }

        // a verdade, pelo extrato do banco: quantas vezes cada referência saiu e quantas voltaram
        Map<String, int[]> noBanco = new LinkedHashMap<>();
        for (Fechamento f : dias) {
            for (LinhaDoExtrato l : f.extrato()) {
                int[] c = noBanco.computeIfAbsent(l.referencia(), k -> new int[2]);
                if (l.tipo() == LinhaDoExtrato.Tipo.DEBITO) c[0]++;
                if (l.tipo() == LinhaDoExtrato.Tipo.DEVOLUCAO) c[1]++;
            }
        }
        LocalDate ultimo = dias.get(dias.size() - 1).dia();
        long semExecucao = 0, devolvidasNaoCreditadas = 0, pagasEmDobro = 0;
        Map<String, Long> verdade = new LinkedHashMap<>();
        for (Transferencia t : enviadas.values()) {
            int[] c = noBanco.getOrDefault(t.referencia(), new int[2]);
            int liquidas = c[0] - c[1];
            if (liquidas >= 1) {
                verdade.merge(t.cliente(), t.centavos(), Long::sum);
            }
            if (c[0] == 0 && !t.liquidacaoEsperada().isAfter(ultimo)) semExecucao += t.centavos();
            if (c[0] >= 1 && liquidas == 0) devolvidasNaoCreditadas += t.centavos();
            if (liquidas > 1) pagasEmDobro += (liquidas - 1) * t.centavos();
        }

        int alarmes = 0, bateuComErro = 0, conciliadas = 0, tarifas = 0, devolucoes = 0, copias = 0;
        Set<String> quebras = new HashSet<>();
        int nSoNoBanco = 0, nSoNaPlataforma = 0, nDivergencias = 0;
        for (Fechamento f : dias) {
            boolean erroNovo = f.depois().devolucoes() + f.depois().devolucoesDeCopia() > 0;
            for (Resultado.Quebra q : f.depois().quebras()) {
                if (quebras.add(q.tipo() + q.referencia())) {
                    erroNovo = true;
                    switch (q.tipo()) {
                        case SO_NO_BANCO -> nSoNoBanco++;
                        case SO_NA_PLATAFORMA -> nSoNaPlataforma++;
                        case DIVERGENCIA -> nDivergencias++;
                    }
                }
            }
            if (f.antes().equals("conciliado")) {
                bateuComErro += erroNovo ? 1 : 0;
            } else {
                alarmes++;
            }
            conciliadas += f.depois().conciliadas();
            tarifas += f.depois().tarifas();
            devolucoes += f.depois().devolucoes();
            copias += f.depois().devolucoesDeCopia();
        }
        long naoBate = 0;
        for (String c : m.livro.clientes()) {
            long esperado = SALDO_INICIAL - verdade.getOrDefault(c, 0L);
            naoBate += Math.abs(m.livro.saldoEfetivado(c) - esperado);
        }

        Console.say("%d dias úteis, %d transferências, %d linhas de extrato", dias.size(), enviadas.size(),
                dias.stream().mapToInt(f -> f.extrato().size()).sum());
        Console.section("antes: conciliação pelo total");
        Console.say("dias com \"diferença\": %d de %d; dias que \"bateram\" com erro dentro: %d", alarmes, dias.size(), bateuComErro);
        Console.say("clientes debitados por transferência que o banco não executou: %s", Console.brl(semExecucao));
        Console.say("devoluções que voltaram ao banco e não ao cliente:           %s", Console.brl(devolvidasNaoCreditadas));
        Console.say("execuções em dobro, pagas pela plataforma sem ninguém ver:   %s", Console.brl(pagasEmDobro));
        Console.section("depois: item a item, com a janela");
        Console.say("%d conciliadas; resolvidas sozinhas: %d tarifas e %d devoluções estornadas", conciliadas, tarifas, devolucoes);
        long soNaPlataformaAberta = m.livro.pendentes().stream().filter(t -> !t.liquidacaoEsperada().isAfter(ultimo))
                .mapToLong(Transferencia::centavos).sum();
        Console.say("quebras no mês: %d só no banco, %d só na plataforma, %d divergências%s", nSoNoBanco, nSoNaPlataforma, nDivergencias,
                copias == 0 ? "" : "; " + copias + (copias == 1 ? " devolução fechou uma execução em dobro" : " devoluções fecharam execuções em dobro"));
        Console.say("em aberto no fim: %s a pedir de volta ao banco, %s a estornar a clientes",
                Console.brl(m.livro.aRecuperarDoBanco()), Console.brl(soNaPlataformaAberta));
        Console.say("em trânsito no fim: %d; saldo efetivado dos clientes contra o extrato do banco: %s",
                dias.get(dias.size() - 1).depois().emTransito().size(), naoBate == 0 ? "bate" : "diferença de " + Console.brl(naoBate));
    }

    record Fechamento(LocalDate dia, List<LinhaDoExtrato> extrato, String antes, Resultado depois) {
    }

    /** O Boreal e a plataforma: o mesmo envio, registrado nos dois livros. */
    private static final class Mundo {

        final SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        final ExtratosDoBanco extratos = sim.extratos("Boreal");
        final LivroSimples livroSimples = new LivroSimples();
        final ConciliacaoPorTotal porTotal = new ConciliacaoPorTotal(livroSimples);
        final Livro livro = new Livro();
        final ContratoDeLiquidacao contrato = new ContratoDeLiquidacao();
        final Conciliador conciliador = new Conciliador(livro, contrato);
        boolean repeteNoTimeout = true;
        private int sequencia;

        Mundo() {
            for (int i = 1; i <= 5; i++) {
                livroSimples.abrir("cli-" + i, SALDO_INICIAL);
                livro.abrir("cli-" + i, SALDO_INICIAL);
            }
        }

        LocalDateTime agora() {
            return LocalDateTime.ofInstant(sim.relogio().agora(), ZoneOffset.UTC);
        }

        Transferencia enviar(String cliente, long centavos, Operacao op, LocalTime hora) {
            LocalDateTime alvo = agora().toLocalDate().atTime(hora);
            if (alvo.isAfter(agora())) {
                sim.relogio().avancar(Duration.between(agora(), alvo));
            }
            LocalDateTime enviadaEm = agora();
            String ref = String.format("T-%03d", ++sequencia);
            PedidoDeTransferencia pedido = new PedidoDeTransferencia(ref, "conta-destino", centavos, op, null);
            if (!tentar(pedido) && repeteNoTimeout) {
                tentar(pedido);                                     // o Boreal não tem chave: repetir pode duplicar
            }
            Transferencia t = new Transferencia(ref, cliente, centavos, op, contrato.liquidacaoEsperada(op, enviadaEm));
            livroSimples.registrarEnvio(ref, cliente, centavos, enviadaEm.toLocalDate());
            livro.registrarEnvio(t);
            return t;
        }

        private boolean tentar(PedidoDeTransferencia pedido) {
            try {
                sim.enviar("Boreal", pedido);
                return true;
            } catch (TempoEsgotado e) {
                return false;
            }
        }

        /** Fecha o dia: o extrato fica pronto, as duas versões conciliam, e o relógio vai ao próximo dia útil às 09:00. */
        Fechamento fechar() {
            LocalDate dia = agora().toLocalDate();
            List<LinhaDoExtrato> extrato = extratos.extrato(dia);
            Fechamento f = new Fechamento(dia, extrato, porTotal.conferir(dia, extrato), conciliador.conciliar(dia, extrato));
            LocalDateTime amanha = ExtratosDoBanco.proximoDiaUtil(dia).atTime(9, 0);
            sim.relogio().avancar(Duration.between(agora(), amanha));
            return f;
        }

        void mostrar(String evento, String cliente) {
            Console.say("%-47s antes %-12s · depois: efetivado %-12s disponível %s", evento, Console.brl(livroSimples.saldo(cliente)),
                    Console.brl(livro.saldoEfetivado(cliente)), Console.brl(livro.saldoDisponivel(cliente)));
        }
    }
}
