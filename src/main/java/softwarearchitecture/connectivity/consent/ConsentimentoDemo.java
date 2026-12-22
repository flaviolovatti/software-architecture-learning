package softwarearchitecture.connectivity.consent;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.consent.after.AcessoAosDados;
import softwarearchitecture.connectivity.consent.after.Consentimento;
import softwarearchitecture.connectivity.consent.after.DadosDoCliente;
import softwarearchitecture.connectivity.consent.after.Leitura;
import softwarearchitecture.connectivity.consent.after.Permissao;
import softwarearchitecture.connectivity.consent.after.Revogacoes;
import softwarearchitecture.connectivity.consent.before.ConexaoIngenua;
import softwarearchitecture.connectivity.simulator.OpenFinanceDoBanco;
import softwarearchitecture.connectivity.simulator.Relogio;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static softwarearchitecture.connectivity.consent.after.Permissao.SALDOS;
import static softwarearchitecture.connectivity.consent.after.Permissao.TRANSACOES;

/**
 * Conectividade bancária: gestão de consentimento no modelo do Open Finance.
 * A plataforma lê saldos e transações de clientes no Aurora, com o consentimento de cada um. O cliente revoga
 * no banco sem a plataforma saber, revoga na plataforma, deixa o consentimento expirar ou renova.
 */
public final class ConsentimentoDemo {

    private static final long SEMENTE = 16;
    private static final Duration UM_ANO = Duration.ofDays(365);

    public static void main(String[] args) {
        cenario1Agregado();
        cenarios2e3RevogadoNoBanco();
        cenario4RevogadoNaPlataforma();
        cenario5ExpiracaoERenovacao();
        cenario6UmAno();
    }

    private static void cenario1Agregado() {
        Console.title("1. O agregado: quem pode ler o quê, até quando");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Relogio relogio = sim.relogio();
        OpenFinanceDoBanco aurora = sim.openFinance("Aurora");
        AcessoAosDados acesso = new AcessoAosDados(aurora, relogio, new DadosDoCliente());
        try {
            Consentimento.solicitar("c-0", "cli-1", Set.of(SALDOS), relogio.agora(), Duration.ofDays(400));
        } catch (IllegalArgumentException e) {
            Console.say("pedir 400 dias de validade                → recusado: %s", e.getMessage());
        }
        Consentimento atrasado = Consentimento.solicitar("c-1", "cli-1", Set.of(SALDOS), relogio.agora(), UM_ANO);
        String idAtrasado = aurora.criarConsentimento("cli-1", Set.of(SALDOS.codigo()), relogio.agora().plus(UM_ANO));
        relogio.avancar(Duration.ofMinutes(61));
        Console.say("o cliente autoriza 61 minutos depois       → banco: %s · plataforma: %s",
                aurora.clienteAutoriza(idAtrasado) ? "AUTHORISED" : aurora.status(idAtrasado), autorizar(atrasado, null, relogio));

        Consentimento c = Consentimento.solicitar("c-2", "cli-1", Set.of(SALDOS), relogio.agora(), UM_ANO);
        String id = aurora.criarConsentimento("cli-1", Set.of(SALDOS.codigo()), c.expiraEm());
        relogio.avancar(Duration.ofMinutes(3));
        aurora.clienteAutoriza(id);
        Console.say("autorizado em 3 minutos, só saldos         → plataforma: %s", autorizar(c, id, relogio));
        Console.say("ler saldos                                 → %s", acesso.ler(c, SALDOS));
        Console.say("ler transações                             → %s", acesso.ler(c, TRANSACOES));
        relogio.avancar(Duration.ofDays(335));
        Console.say("335 dias depois: avisar a renovação?       → %s", c.avisarRenovacao(relogio.agora()) ? "sim, uma vez" : "não");
        Console.say("e no dia seguinte?                         → %s", c.avisarRenovacao(relogio.agora().plus(Duration.ofDays(1))) ? "sim" : "não, já avisou");
        relogio.avancar(Duration.ofDays(30));
        Console.say("365 dias depois, ler saldos                → %s", acesso.ler(c, SALDOS));
        Console.say("chamadas ao banco no cenário: %d (a de transações e a do dia 365 nem saíram da plataforma)", aurora.chamadas());
    }

    private static String autorizar(Consentimento c, String idNoBanco, Relogio relogio) {
        c.autorizado(idNoBanco, relogio.agora());
        return c.estado() + (c.motivo().isEmpty() ? "" : " (" + c.motivo() + ")");
    }

    private static void cenarios2e3RevogadoNoBanco() {
        Console.title("2. Antes: o cliente revoga no app do banco, e a plataforma não fica sabendo");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        OpenFinanceDoBanco aurora = sim.openFinance("Aurora");
        ConexaoIngenua antes = new ConexaoIngenua(aurora);
        String id = aurora.criarConsentimento("cli-1", Set.of(SALDOS.codigo()), sim.relogio().agora().plus(UM_ANO));
        aurora.clienteAutoriza(id);
        antes.conectar("cli-1", id);
        for (int dia = 0; dia < 40; dia++) {
            if (dia == 10) {
                aurora.clienteRevogaNoBanco(id);
            }
            antes.atualizar("cli-1");
            sim.relogio().avancar(Duration.ofDays(1));
        }
        Console.say("40 dias de atualização diária; o cliente só consentiu saldos e revogou no banco no dia 10");
        Console.say("chamadas ao banco: %d, recusadas: %d (%d por transações, que nunca foram consentidas)",
                aurora.chamadas(), aurora.recusadas(), aurora.semPermissao());
        Console.say("\"erros temporários\" no log: %d; o banco diz: %s", antes.errosTemporarios(), aurora.status(id));
        Console.say("o app ainda mostra: %s (do dia 9)", antes.exibir("cli-1", SALDOS.codigo()).orElse("nada"));
        Console.say("30 dias de 403 tratados como instabilidade, e um saldo de um mês atrás exibido como atual.");

        Console.title("3. Depois: o primeiro 403 com o motivo encerra o consentimento e apaga os dados");
        sim = new SimuladorDeBancos(SEMENTE);
        aurora = sim.openFinance("Aurora");
        DadosDoCliente dados = new DadosDoCliente();
        AcessoAosDados acesso = new AcessoAosDados(aurora, sim.relogio(), dados);
        Consentimento c = Consentimento.solicitar("c-1", "cli-1", Set.of(SALDOS), sim.relogio().agora(), UM_ANO);
        id = aurora.criarConsentimento("cli-1", Set.of(SALDOS.codigo()), c.expiraEm());
        aurora.clienteAutoriza(id);
        c.autorizado(id, sim.relogio().agora());
        for (int dia = 0; dia < 40; dia++) {
            if (dia == 10) {
                aurora.clienteRevogaNoBanco(id);
            }
            for (Permissao p : c.permissoes()) {
                String r = acesso.ler(c, p).toString();
                if (dia >= 9 && dia <= 11) {
                    Console.say("dia %2d: %s", dia, r);
                }
            }
            sim.relogio().avancar(Duration.ofDays(1));
        }
        Console.say("chamadas ao banco: %d, recusadas: %d · consentimento: %s (%s)", aurora.chamadas(), aurora.recusadas(), c.estado(), c.motivo());
        Console.say("o app mostra: %s", dados.exibir(c.id(), SALDOS).orElse("nada; o cliente é convidado a conectar de novo"));
        Console.say("Uma chamada recusada, não trinta. E a plataforma só pede o que o cliente consentiu.");
    }

    private static void cenario4RevogadoNaPlataforma() {
        Console.title("4. O cliente revoga no app da plataforma");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        OpenFinanceDoBanco aurora = sim.openFinance("Aurora");
        ConexaoIngenua antes = new ConexaoIngenua(aurora);
        String idAntes = aurora.criarConsentimento("cli-1", Set.of(SALDOS.codigo()), sim.relogio().agora().plus(UM_ANO));
        aurora.clienteAutoriza(idAntes);
        antes.conectar("cli-1", idAntes);
        antes.atualizar("cli-1");
        antes.desconectar("cli-1");
        Console.say("antes:  desconecta → no banco: %s · dados guardados: %s", aurora.status(idAntes), antes.temDados("cli-1") ? "sim" : "não");

        DadosDoCliente dados = new DadosDoCliente();
        AcessoAosDados acesso = new AcessoAosDados(aurora, sim.relogio(), dados);
        Revogacoes revogacoes = new Revogacoes(aurora, dados);
        Consentimento c = Consentimento.solicitar("c-1", "cli-1", Set.of(SALDOS), sim.relogio().agora(), UM_ANO);
        String id = aurora.criarConsentimento("cli-1", Set.of(SALDOS.codigo()), c.expiraEm());
        aurora.clienteAutoriza(id);
        c.autorizado(id, sim.relogio().agora());
        acesso.ler(c, SALDOS);
        aurora.falharProximasRevogacoes(2);
        revogacoes.clienteRevogou(c);
        Console.say("depois: revoga → plataforma: %s, dados guardados: %s · no banco: %s · avisos pendentes: %d",
                c.estado(), dados.tem(c.id()) ? "sim" : "não", aurora.status(id), revogacoes.pendentes());
        for (int rodada = 1; rodada <= 3; rodada++) {
            sim.relogio().avancar(Duration.ofMinutes(5));
            Console.say("        %d min: %s · no banco: %s", rodada * 5, String.join(", ", revogacoes.avisarOBanco()), aurora.status(id));
        }
        Console.say("        ler saldos enquanto o banco não confirmava → %s", acesso.ler(c, SALDOS));
        Console.say("Antes, o consentimento seguiu válido no banco por mais 11 meses. Depois, o efeito local é imediato e o banco é avisado até confirmar.");
    }

    private static void cenario5ExpiracaoERenovacao() {
        Console.title("5. Expiração: avisar antes, e renovar é um consentimento novo");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        OpenFinanceDoBanco aurora = sim.openFinance("Aurora");
        ConexaoIngenua antes = new ConexaoIngenua(aurora);
        String idAntes = aurora.criarConsentimento("cli-1", Set.of(SALDOS.codigo()), sim.relogio().agora().plus(UM_ANO));
        aurora.clienteAutoriza(idAntes);
        antes.conectar("cli-1", idAntes);

        DadosDoCliente dados = new DadosDoCliente();
        AcessoAosDados acesso = new AcessoAosDados(aurora, sim.relogio(), dados);
        Revogacoes revogacoes = new Revogacoes(aurora, dados);
        Map<String, Consentimento> atual = new LinkedHashMap<>();
        for (String cliente : List.of("cli-1", "cli-2")) {
            atual.put(cliente, novo(cliente, Set.of(SALDOS), aurora, sim.relogio(), "c-" + cliente));
        }
        int errosAntes = 0;
        for (int dia = 0; dia <= 375; dia++) {
            antes.atualizar("cli-1");
            for (Consentimento c : List.copyOf(atual.values())) {
                if (c.avisarRenovacao(sim.relogio().agora())) {
                    if (c.cliente().equals("cli-1")) {
                        Consentimento renovado = novo(c.cliente(), c.permissoes(), aurora, sim.relogio(), c.id() + "-r");
                        atual.put(c.cliente(), renovado);
                        revogacoes.clienteRevogou(c);
                        revogacoes.avisarOBanco();
                        Console.say("dia %d: aviso aos dois clientes; cli-1 renova (novo consentimento, até o dia %d), cli-2 não",
                                dia, dia + 365);
                    }
                }
                Leitura l = acesso.ler(atual.get(c.cliente()), SALDOS);
                if (dia == 365) {
                    Console.say("dia 365: depois, %s → %s", c.cliente(), l);
                }
            }
            if (dia == 365) {
                errosAntes = antes.errosTemporarios();
            }
            sim.relogio().avancar(Duration.ofDays(1));
        }
        Console.say("dia 375: antes, cli-1 ainda \"conectado\"; o log de \"erros temporários\", que tinha 1 por dia (as transações"
                + " nunca consentidas), passou a %d por dia; o app mostra %s", (antes.errosTemporarios() - errosAntes) / 10,
                antes.exibir("cli-1", SALDOS.codigo()).orElse("nada"));
        Console.say("Antes, ninguém avisa, a conexão para no dia 365 e o app segue mostrando o último saldo. "
                + "Depois, quem renovou nem percebe; quem não renovou perde o acesso sem a plataforma chamar o banco.");
    }

    private static Consentimento novo(String cliente, Set<Permissao> permissoes, OpenFinanceDoBanco banco, Relogio relogio, String id) {
        Consentimento c = Consentimento.solicitar(id, cliente, permissoes, relogio.agora(), UM_ANO);
        Set<String> codigos = new LinkedHashSet<>();
        permissoes.forEach(p -> codigos.add(p.codigo()));
        String idNoBanco = banco.criarConsentimento(cliente, codigos, c.expiraEm());
        banco.clienteAutoriza(idNoBanco);
        c.autorizado(idNoBanco, relogio.agora());
        return c;
    }

    /** O que cada cliente vai fazer no ano, sorteado pela semente. As duas versões veem os mesmos clientes. */
    private record Perfil(String cliente, int comeca, Set<Permissao> permissoes, boolean autorizaATempo,
                          int revogaNoBanco, int revogaNaPlataforma, boolean renovaSeAvisado) {
    }

    private static void cenario6UmAno() {
        Console.title("6. Um ano de 120 clientes, com revogações e renovações sorteadas pela semente " + SEMENTE);
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Relogio relogio = sim.relogio();
        Instant inicio = relogio.agora();
        OpenFinanceDoBanco bancoAntes = sim.openFinance("Boreal");     // duas cópias da mesma API, uma por versão
        OpenFinanceDoBanco bancoDepois = sim.openFinance("Aurora");
        List<Perfil> perfis = new ArrayList<>();
        for (int i = 1; i <= 120; i++) {
            int comeca = (int) sim.sortearAte(29);
            Set<Permissao> permissoes = sim.sortear(0.5) ? EnumSet.of(SALDOS, TRANSACOES) : EnumSet.of(SALDOS);
            boolean aTempo = !sim.sortear(0.08);
            int noBanco = sim.sortear(0.2) ? comeca + 1 + (int) sim.sortearAte(330) : -1;
            int naPlataforma = sim.sortear(0.1) ? comeca + 1 + (int) sim.sortearAte(330) : -1;
            perfis.add(new Perfil("cli-" + i, comeca, permissoes, aTempo, noBanco, naPlataforma, sim.sortear(0.7)));
        }

        ConexaoIngenua antes = new ConexaoIngenua(bancoAntes);
        Map<String, String> idAntes = new LinkedHashMap<>();
        Set<String> desconectados = new LinkedHashSet<>();
        DadosDoCliente dados = new DadosDoCliente();
        AcessoAosDados acesso = new AcessoAosDados(bancoDepois, relogio, dados);
        Revogacoes revogacoes = new Revogacoes(bancoDepois, dados);
        Map<String, Consentimento> atual = new LinkedHashMap<>();
        int avisos = 0, renovados = 0;
        long exibidoSemConsentimentoAntes = 0, exibidoSemConsentimentoDepois = 0, vivosAntes = 0, vivosDepois = 0;

        for (int dia = 0; dia < 420; dia++) {
            Instant alvo = inicio.plus(Duration.ofDays(dia));
            if (alvo.isAfter(relogio.agora())) {
                relogio.avancar(Duration.between(relogio.agora(), alvo));
            }
            for (Perfil p : perfis) {
                if (dia == p.comeca()) {
                    Set<String> codigos = new LinkedHashSet<>();
                    p.permissoes().forEach(x -> codigos.add(x.codigo()));
                    Consentimento c = Consentimento.solicitar("c-" + p.cliente(), p.cliente(), p.permissoes(), relogio.agora(), UM_ANO);
                    String ida = bancoAntes.criarConsentimento(p.cliente(), codigos, c.expiraEm());
                    String idd = bancoDepois.criarConsentimento(p.cliente(), codigos, c.expiraEm());
                    relogio.avancar(Duration.ofMinutes(p.autorizaATempo() ? 4 : 75));
                    if (bancoAntes.clienteAutoriza(ida)) {
                        antes.conectar(p.cliente(), ida);
                        idAntes.put(p.cliente(), ida);
                    }
                    bancoDepois.clienteAutoriza(idd);
                    c.autorizado(idd, relogio.agora());
                    atual.put(p.cliente(), c);
                }
                if (dia == p.revogaNoBanco() && atual.containsKey(p.cliente())) {
                    if (idAntes.containsKey(p.cliente())) {
                        bancoAntes.clienteRevogaNoBanco(idAntes.get(p.cliente()));
                    }
                    if (atual.get(p.cliente()).idNoBanco() != null) {
                        bancoDepois.clienteRevogaNoBanco(atual.get(p.cliente()).idNoBanco());
                    }
                }
                if (dia == p.revogaNaPlataforma() && atual.containsKey(p.cliente())) {
                    antes.desconectar(p.cliente());
                    desconectados.add(p.cliente());
                    revogacoes.clienteRevogou(atual.get(p.cliente()));
                }
            }
            revogacoes.avisarOBanco();
            for (String cl : desconectados) {
                if (idAntes.containsKey(cl) && bancoAntes.ativo(idAntes.get(cl))) {
                    vivosAntes++;
                }
                Consentimento c = atual.get(cl);
                if (c.idNoBanco() != null && bancoDepois.ativo(c.idNoBanco())) {
                    vivosDepois++;
                }
            }
            for (Perfil p : perfis) {
                antes.atualizar(p.cliente());
                Consentimento c = atual.get(p.cliente());
                if (c == null) {
                    continue;
                }
                if (c.avisarRenovacao(relogio.agora())) {
                    avisos++;
                    if (p.renovaSeAvisado()) {
                        Consentimento renovado = novo(p.cliente(), c.permissoes(), bancoDepois, relogio, c.id() + "-r" + dia);
                        revogacoes.clienteRevogou(c);
                        atual.put(p.cliente(), renovado);
                        c = renovado;
                        renovados++;
                    }
                }
                for (Permissao x : c.permissoes()) {
                    acesso.ler(c, x);
                }
                String ida = idAntes.get(p.cliente());
                if (antes.exibir(p.cliente(), SALDOS.codigo()).isPresent() && (ida == null || !bancoAntes.ativo(ida))) {
                    exibidoSemConsentimentoAntes++;
                }
                if (dados.exibir(c.id(), SALDOS).isPresent() && (c.idNoBanco() == null || !bancoDepois.ativo(c.idNoBanco()))) {
                    exibidoSemConsentimentoDepois++;
                }
            }
        }

        long retidosAntes = perfis.stream().filter(p -> antes.temDados(p.cliente())
                && (!idAntes.containsKey(p.cliente()) || !bancoAntes.ativo(idAntes.get(p.cliente())) || desconectados.contains(p.cliente()))).count();
        long retidosDepois = atual.values().stream().filter(c -> dados.tem(c.id())
                && (c.idNoBanco() == null || !bancoDepois.ativo(c.idNoBanco()))).count();
        long conectadosAntes = idAntes.values().stream().filter(bancoAntes::ativo).filter(id -> !desconectados.contains(clienteDe(idAntes, id))).count();
        long conectadosDepois = atual.values().stream().filter(c -> c.estado() == Consentimento.Estado.AUTORIZADO).count();

        Console.say("420 dias; %d clientes desconectaram pela plataforma; %d avisos de renovação, %d renovados (só o depois avisa)",
                desconectados.size(), avisos, renovados);
        System.out.println();
        Console.say("%-58s %10s %10s", "", "antes", "depois");
        Console.say("%-58s %10d %10d", "chamadas à API do banco", bancoAntes.chamadas(), bancoDepois.chamadas());
        Console.say("%-58s %10d %10d", "chamadas recusadas (403)", bancoAntes.recusadas(), bancoDepois.recusadas());
        Console.say("%-58s %10d %10d", "  pedindo um dado que o cliente não consentiu", bancoAntes.semPermissao(), bancoDepois.semPermissao());
        Console.say("%-58s %10d %10d", "dias-cliente exibindo saldo sem consentimento válido", exibidoSemConsentimentoAntes, exibidoSemConsentimentoDepois);
        Console.say("%-58s %10d %10d", "clientes com dados guardados sem consentimento, no fim", retidosAntes, retidosDepois);
        Console.say("%-58s %10d %10d", "dias-cliente desconectado com consentimento ativo no banco", vivosAntes, vivosDepois);
        Console.say("%-58s %10d %10d", "clientes conectados no fim", conectadosAntes, conectadosDepois);
    }

    private static String clienteDe(Map<String, String> ids, String id) {
        return ids.entrySet().stream().filter(e -> e.getValue().equals(id)).map(Map.Entry::getKey).findFirst().orElse("");
    }
}
