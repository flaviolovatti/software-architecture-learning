package softwarearchitecture.testing.doubles;

import softwarearchitecture.common.Console;
import softwarearchitecture.testing.doubles.after.ComGravador;
import softwarearchitecture.testing.doubles.after.ConfirmarInscricao;
import softwarearchitecture.testing.doubles.after.ConfirmarInscricaoRefatorada;
import softwarearchitecture.testing.doubles.after.ContratoDeInscricoes;
import softwarearchitecture.testing.doubles.after.Dubles.AuditoriaDummy;
import softwarearchitecture.testing.doubles.after.Dubles.InscricoesFake;
import softwarearchitecture.testing.doubles.after.Dubles.MensageiroSpy;
import softwarearchitecture.testing.doubles.after.Dubles.RelogioStub;
import softwarearchitecture.testing.doubles.after.Gravador;
import softwarearchitecture.testing.doubles.after.Inscricao;
import softwarearchitecture.testing.doubles.after.InscricoesTabela;
import softwarearchitecture.testing.doubles.after.MiniTeste;
import softwarearchitecture.testing.doubles.after.Portas.Auditoria;
import softwarearchitecture.testing.doubles.after.Portas.Inscricoes;
import softwarearchitecture.testing.doubles.after.Portas.Mensageiro;
import softwarearchitecture.testing.doubles.before.ConfirmarInscricaoAcoplada;

import java.time.LocalDateTime;
import java.util.List;

import static softwarearchitecture.testing.doubles.after.MiniTeste.afirmar;

/**
 * Test doubles: dummy, stub, fake, spy e mock.
 * Cenário: confirmar a inscrição de uma pessoa num curso. Quatro cenários: o caso de uso que não dá para testar,
 * os cinco tipos de dublê, o teste frágil depois de uma refatoração e o fake que mentia.
 */
public final class TestDoublesDemo {

    private static final LocalDateTime NOVE = LocalDateTime.parse("2026-03-10T09:00");

    public static void main(String[] args) {
        cenario1SemComoTestar();
        cenario2CincoDubles();
        cenario3RefatoracaoQuebraOMock();
        cenario4FakeQueMentia();
    }

    private static void cenario1SemComoTestar() {
        Console.title("1. Antes: o caso de uso cria o próprio relógio, banco e e-mail");
        ConfirmarInscricaoAcoplada caso = new ConfirmarInscricaoAcoplada();
        boolean passou = MiniTeste.rodar("a inscrição guarda o horário das 9h", () -> {
            Inscricao i = caso.executar("Ana", "java");
            afirmar(i.quando().equals(NOVE), "esperava 09:00 e veio a hora atual do sistema");
        });
        Console.say("o teste não consegue passar: o horário é o do sistema. Efeitos colaterais do teste: %d e-mail real disparado, %d linha no banco único.",
                ConfirmarInscricaoAcoplada.emailsReais, ConfirmarInscricaoAcoplada.total());
        Console.say("passou = %s", passou);
    }

    private static void cenario2CincoDubles() {
        Console.title("2. Cinco dublês, cinco papéis");
        MiniTeste.rodar("FAKE + STUB: a inscrição é guardada com o horário do relógio parado", () -> {
            var fake = new InscricoesFake(true);
            var caso = new ConfirmarInscricao(fake, new MensageiroSpy(), new RelogioStub(NOVE), e -> { });
            Inscricao i = caso.executar("Ana", "java");
            afirmar(i.quando().equals(NOVE), "o stub devolve sempre 9h");
            afirmar(fake.total() == 1, "o fake guarda de verdade");
        });
        MiniTeste.rodar("SPY: o e-mail enviado pode ser conferido depois", () -> {
            var spy = new MensageiroSpy();
            new ConfirmarInscricao(new InscricoesFake(true), spy, new RelogioStub(NOVE), e -> { }).executar("Bruno", "sql");
            afirmar(spy.enviados.equals(List.of("Bruno | Inscrição confirmada em sql")), "enviados = " + spy.enviados);
        });
        MiniTeste.rodar("DUMMY: a consulta não toca no relógio nem na auditoria, e o dummy garante isso", () -> {
            var fake = new InscricoesFake(true);
            fake.salvar(new Inscricao("Carla", "java", NOVE));
            var caso = new ConfirmarInscricao(fake, (para, assunto) -> { throw new AssertionError("não deveria enviar"); },
                    new RelogioStub(NOVE), new AuditoriaDummy());
            afirmar(caso.jaInscrito("Carla", "java"), "Carla deveria constar como inscrita");
            afirmar(!caso.jaInscrito("Carla", "sql"), "Carla não está no curso sql");
        });
        MiniTeste.rodar("DUMMY acusa uma dependência escondida: um teste que passou o dummy e mandou executar", () -> {
            new ConfirmarInscricao(new InscricoesFake(true), new MensageiroSpy(), new RelogioStub(NOVE), new AuditoriaDummy())
                    .executar("Davi", "java");
        });
        Console.say("(o último ✗ é proposital: executar() audita, e o dummy mostrou que o teste dependia disso sem dizer)");
    }

    @FunctionalInterface
    private interface Montador {
        ConfirmarInscricao montar(Inscricoes inscricoes, Mensageiro mensageiro, Auditoria auditoria);
    }

    private static void cenario3RefatoracaoQuebraOMock() {
        Console.title("3. Refatoração sem mudar o comportamento: o teste de estado passa, o de interação quebra");
        Montador v1 = (i, m, a) -> new ConfirmarInscricao(i, m, new RelogioStub(NOVE), a);
        Montador v2 = (i, m, a) -> new ConfirmarInscricaoRefatorada(i, m, new RelogioStub(NOVE), a);
        Console.section("versão 1");
        rodarTestes(v1);
        Console.section("versão 2 (refatorada: auditoria antes do aviso, sem a conferência prévia)");
        rodarTestes(v2);
    }

    private static void rodarTestes(Montador montador) {
        MiniTeste.rodar("teste de ESTADO (fake + spy): inscreve e avisa uma vez", () -> {
            var fake = new InscricoesFake(true);
            var spy = new MensageiroSpy();
            montador.montar(fake, spy, e -> { }).executar("Ana", "java");
            afirmar(fake.total() == 1 && spy.enviados.size() == 1, "inscreve e avisa uma vez");
        });
        MiniTeste.rodar("teste de ESTADO: recusa inscrição repetida", () -> {
            var caso = montador.montar(new InscricoesFake(true), new MensageiroSpy(), e -> { });
            caso.executar("Ana", "java");
            try {
                caso.executar("Ana", "java");
                afirmar(false, "deveria recusar");
            } catch (IllegalStateException esperado) {
                // ok
            }
        });
        MiniTeste.rodar("teste de INTERAÇÃO (mock): existe → salvar → enviar → registrar", () -> {
            Gravador g = new Gravador();
            montador.montar(ComGravador.inscricoes(new InscricoesFake(true), g), ComGravador.mensageiro(g), ComGravador.auditoria(g))
                    .executar("Ana", "java");
            afirmar(g.chamadas().equals(List.of("inscricoes.existe", "inscricoes.salvar", "mensageiro.enviar", "auditoria.registrar")),
                    "chamadas = " + g.chamadas());
        });
    }

    private static void cenario4FakeQueMentia() {
        Console.title("4. O mesmo contrato contra o fake e contra o \"banco\": o fake que aceita duplicada é pego");
        List<String> falhasDoFake = ContratoDeInscricoes.falhas(() -> new InscricoesFake(false));
        Console.say("fake ingênuo: %s", falhasDoFake.isEmpty() ? "cumpre o contrato" : falhasDoFake);
        Console.say("fake corrigido: %s", ContratoDeInscricoes.falhas(() -> new InscricoesFake(true)).isEmpty() ? "cumpre o contrato" : "falha");
        Console.say("\"banco\" com unicidade: %s", ContratoDeInscricoes.falhas(InscricoesTabela::new).isEmpty() ? "cumpre o contrato" : "falha");
    }

    private TestDoublesDemo() {
    }
}
