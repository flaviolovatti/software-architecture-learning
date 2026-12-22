package softwarearchitecture.connectivity.statemachine;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.simulator.Fato;
import softwarearchitecture.connectivity.simulator.MensagemDoBanco;
import softwarearchitecture.connectivity.simulator.Operacao;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.connectivity.statemachine.after.ServicoDeTransferencias;
import softwarearchitecture.connectivity.statemachine.after.ServicoDeTransferencias.Recebimento;
import softwarearchitecture.connectivity.statemachine.after.dominio.Evento;
import softwarearchitecture.connectivity.statemachine.after.dominio.Transferencia;
import softwarearchitecture.connectivity.statemachine.after.integracao.AclAurora;
import softwarearchitecture.connectivity.statemachine.after.integracao.AclBoreal;
import softwarearchitecture.connectivity.statemachine.after.integracao.AclCerrado;
import softwarearchitecture.connectivity.statemachine.after.integracao.TradutorDeStatus;
import softwarearchitecture.connectivity.statemachine.before.ServicoLegado;
import softwarearchitecture.connectivity.statemachine.before.TransferenciaLegada;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import static softwarearchitecture.connectivity.simulator.Operacao.CONVENCIONAL;
import static softwarearchitecture.connectivity.simulator.Operacao.INSTANTANEA;

/**
 * Conectividade bancária: máquina de estados canônica e camada anticorrupção de status por banco.
 * Cenário: uma plataforma que envia transferências por três bancos simulados, cada um com o seu dialeto.
 */
public final class MaquinaDeEstadosDemo {

    private static final long SEMENTE = 11;
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneOffset.UTC);
    private static final List<TradutorDeStatus> TRADUTORES = List.of(new AclAurora(), new AclBoreal(), new AclCerrado());

    public static void main(String[] args) {
        cenario1CodigoViraRegra();
        cenario2UltimaMensagemGanha();
        cenario3TraducaoNaFronteira();
        cenario4MaquinaDecide();
        cenario5OrdemDeChegada();
        cenario6CodigoNovo();
    }

    private static void cenario1CodigoViraRegra() {
        Console.title("1. Antes: o código do banco vira regra de negócio");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        ServicoLegado legado = new ServicoLegado();
        mostrarLegado(legado, sim.informar("Boreal", "T-1", INSTANTANEA, Fato.RECEBIDA), "RECEBIDA");
        mostrarLegado(legado, sim.informar("Cerrado", "T-2", CONVENCIONAL, Fato.EM_PROCESSAMENTO), "EM_PROCESSAMENTO");
        mostrarLegado(legado, codigoNovoDoCerrado(sim, "T-3"), "(código novo)");
        Console.say("Boreal só aceitou o pedido, e o app avisou o cliente que o dinheiro chegou.");
        Console.say("Cerrado ainda está processando, e o app mostra devolução: \"02\" muda de sentido conforme a operação.");
        Console.say("O código 77 não está em nenhum if, e a transferência fica \"em andamento\" sem ninguém saber.");
    }

    private static void mostrarLegado(ServicoLegado legado, MensagemDoBanco m, String fato) {
        TransferenciaLegada t = new TransferenciaLegada(m.idTransferencia(), m.banco());
        legado.registrarRetorno(t, m);
        Console.say("%-7s %-12s fato real %-16s → código %-6s → tela: %s",
                m.banco(), m.operacao(), fato, "\"" + m.codigo() + "\"", legado.situacaoNaTela(t));
    }

    private static void cenario2UltimaMensagemGanha() {
        Console.title("2. Antes: a última mensagem ganha");
        ServicoLegado legado = new ServicoLegado();
        TransferenciaLegada t = new TransferenciaLegada("T-4", "Aurora");
        for (MensagemDoBanco m : sequenciaDaAurora()) {
            legado.registrarRetorno(t, m);
            Console.say("chega %-4s %-4s (gerada às %s) → tela: %s",
                    m.codigo(), m.detalhe().startsWith("AC") ? m.detalhe() : "", HORA.format(m.instante()), legado.situacaoNaTela(t));
        }
        Console.say("ACSP era a resposta atrasada de uma consulta, e fez a tela voltar para \"em andamento\".");
        Console.say("RJCT contradiz a liquidação, e o botão Reenviar paga a mesma transferência duas vezes.");
    }

    /** Liquidada, depois a resposta atrasada de uma consulta (gerada antes) e uma recusa contraditória. */
    private static List<MensagemDoBanco> sequenciaDaAurora() {
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        MensagemDoBanco atrasada = sim.informar("Aurora", "T-4", INSTANTANEA, Fato.EM_PROCESSAMENTO);
        MensagemDoBanco liquidada = sim.informar("Aurora", "T-4", INSTANTANEA, Fato.LIQUIDADA);
        MensagemDoBanco contraditoria = sim.informar("Aurora", "T-4", INSTANTANEA, Fato.REJEITADA_CONTA_ENCERRADA);
        return List.of(liquidada, atrasada, contraditoria);
    }

    private static void cenario3TraducaoNaFronteira() {
        Console.title("3. Depois: cada banco traduzido na sua camada anticorrupção");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Map<String, TradutorDeStatus> acl = Map.of("Aurora", TRADUTORES.get(0), "Boreal", TRADUTORES.get(1), "Cerrado", TRADUTORES.get(2));
        Console.say("%-30s %-18s %-18s %-20s %s", "fato no banco", "Aurora", "Boreal", "Cerrado instant.", "Cerrado conv.");
        for (Fato f : List.of(Fato.RECEBIDA, Fato.EM_PROCESSAMENTO, Fato.LIQUIDADA, Fato.REJEITADA_SALDO_INSUFICIENTE, Fato.DEVOLVIDA)) {
            String a = celula(acl, sim.informar("Aurora", "T", INSTANTANEA, f));
            String b = celula(acl, sim.informar("Boreal", "T", INSTANTANEA, f));
            String ci = celula(acl, sim.informar("Cerrado", "T", INSTANTANEA, f));
            String cc = celula(acl, sim.informar("Cerrado", "T", CONVENCIONAL, f));
            Console.say("%-30s %-18s %-18s %-20s %s", f, a, b, ci, cc);
        }
        System.out.println();
        Console.say("Aurora AM04, Boreal \"saldo insuficiente \" e Cerrado motivo=3 viram o mesmo SALDO_INSUFICIENTE.");
        Console.say("Boreal: liquidada e devolvida viram \"aceita\". A tradução não inventa o que o banco não disse.");
        Console.say("Cerrado: \"02\" vira devolvida ou aceita conforme a operação, e só a camada do Cerrado sabe disso.");
    }

    private static String celula(Map<String, TradutorDeStatus> acl, MensagemDoBanco m) {
        Evento e = acl.get(m.banco()).traduzir(m);
        String nome = e instanceof Evento.Rejeitada ? "rejeitada" : Evento.descrever(e);
        return m.codigo() + " → " + nome;
    }

    private static void cenario4MaquinaDecide() {
        Console.title("4. Depois: a máquina de estados decide o que vale");
        ServicoDeTransferencias servico = new ServicoDeTransferencias(TRADUTORES);
        Transferencia t = new Transferencia("T-4", "Aurora");
        for (MensagemDoBanco m : sequenciaDaAurora()) {
            Recebimento r = servico.receber(t, m);
            Console.say("chega %-4s (gerada às %s) → %-28s → %-9s estado %s",
                    m.codigo(), HORA.format(m.instante()), r.traducao(), r.efeito(), t.estado());
        }
        Console.say("Reenviar disponível: %s", t.podeReenviar());

        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Transferencia boreal = new Transferencia("T-1", "Boreal");
        Recebimento ok = servico.receber(boreal, sim.informar("Boreal", "T-1", INSTANTANEA, Fato.RECEBIDA));
        Console.say("Boreal \"OK\" → %s → %s, estado %s: o app mostra \"em processamento\" até o arquivo de retorno.",
                ok.traducao(), ok.efeito(), boreal.estado());

        Transferencia saldo = new Transferencia("T-5", "Aurora");
        servico.receber(saldo, sim.informar("Aurora", "T-5", INSTANTANEA, Fato.REJEITADA_SALDO_INSUFICIENTE));
        Transferencia encerrada = new Transferencia("T-6", "Cerrado");
        servico.receber(encerrada, sim.informar("Cerrado", "T-6", CONVENCIONAL, Fato.REJEITADA_CONTA_ENCERRADA));
        Console.say("recusa por saldo insuficiente → Reenviar: %s; por conta encerrada → Reenviar: %s (antes, as duas mostravam o botão)",
                saldo.podeReenviar(), encerrada.podeReenviar());
        Console.say("fila de análise: %s", servico.filaDeAnalise());
    }

    private static void cenario5OrdemDeChegada() {
        Console.title("5. As mesmas três mensagens em ordens diferentes, sorteadas pela semente");
        ServicoLegado legado = new ServicoLegado();
        for (long semente = 1; semente <= 6; semente++) {
            SimuladorDeBancos sim = new SimuladorDeBancos(semente);
            List<MensagemDoBanco> enviadas = List.of(
                    sim.informar("Aurora", "T-7", INSTANTANEA, Fato.RECEBIDA),
                    sim.informar("Aurora", "T-7", INSTANTANEA, Fato.EM_PROCESSAMENTO),
                    sim.informar("Aurora", "T-7", INSTANTANEA, Fato.LIQUIDADA));
            List<MensagemDoBanco> chegada = sim.emOrdemDeChegada(enviadas);

            TransferenciaLegada antes = new TransferenciaLegada("T-7", "Aurora");
            Transferencia depois = new Transferencia("T-7", "Aurora");
            ServicoDeTransferencias servico = new ServicoDeTransferencias(TRADUTORES);
            for (MensagemDoBanco m : chegada) {
                legado.registrarRetorno(antes, m);
                servico.receber(depois, m);
            }
            Console.say("semente %d: chegam %-16s → antes: %-30s depois: %s", semente,
                    String.join(", ", chegada.stream().map(MensagemDoBanco::codigo).toList()),
                    legado.situacaoNaTela(antes), depois.estado());
        }
        Console.say("Antes, o resultado depende de qual mensagem chegou por último. Depois, é sempre LIQUIDADA.");
        Console.say("E cada semente reproduz exatamente a mesma ordem: é isso que o exemplo 18 vai explorar.");
    }

    private static void cenario6CodigoNovo() {
        Console.title("6. Código novo: a fronteira recusa em vez de adivinhar");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        ServicoLegado legado = new ServicoLegado();
        ServicoDeTransferencias servico = new ServicoDeTransferencias(TRADUTORES);
        TransferenciaLegada antes = new TransferenciaLegada("T-8", "Cerrado");
        Transferencia depois = new Transferencia("T-8", "Cerrado");
        for (MensagemDoBanco m : List.of(sim.informar("Cerrado", "T-8", CONVENCIONAL, Fato.RECEBIDA), codigoNovoDoCerrado(sim, "T-8"))) {
            legado.registrarRetorno(antes, m);
            Recebimento r = servico.receber(depois, m);
            Console.say("chega %-3s → antes: tela %-14s | depois: %-12s → %-12s estado %s",
                    "\"" + m.codigo() + "\"", "\"" + legado.situacaoNaTela(antes) + "\"", r.traducao(), r.efeito(), depois.estado());
        }
        Console.say("fila de análise: %s", servico.filaDeAnalise());
        Console.say("A transferência continua ENVIADA e alguém fica sabendo hoje, não quando o cliente reclamar.");
    }

    /** O Cerrado passou a mandar um código que não está na documentação. */
    private static MensagemDoBanco codigoNovoDoCerrado(SimuladorDeBancos sim, String id) {
        return new MensagemDoBanco("Cerrado", id, Operacao.CONVENCIONAL, "77", "", sim.relogio().agora());
    }

    private MaquinaDeEstadosDemo() {
    }
}
