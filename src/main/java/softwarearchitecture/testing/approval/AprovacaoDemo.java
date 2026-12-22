package softwarearchitecture.testing.approval;

import softwarearchitecture.common.Console;
import softwarearchitecture.testing.approval.after.Aprovacao;
import softwarearchitecture.testing.approval.after.Recibo;
import softwarearchitecture.testing.approval.after.Scrubber;
import softwarearchitecture.testing.approval.before.ReciboComRelogio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Approval testing: a saída é um texto que uma pessoa aprova uma vez. Depois disso, o teste compara com o aprovado
 * e mostra um diff legível quando algo muda. O que muda a cada execução precisa ser limpo antes da comparação.
 */
public final class AprovacaoDemo {

    public static void main(String[] args) throws IOException {
        cenario1SemLimpeza();
        cenario2ComLimpeza();
        cenario3MudancaIntencional();
    }

    private static Clock relogioFixo() {
        return Clock.fixed(Instant.parse("2026-12-22T13:00:00Z"), ZoneId.of("America/Sao_Paulo"));
    }

    private static Path pastaTemporaria() throws IOException {
        return Files.createTempDirectory("aprovados");
    }

    private static void cenario1SemLimpeza() throws IOException {
        Console.title("1. Antes: o recibo com relógio e id aleatórios não é aprovável");
        Path pasta = pastaTemporaria();
        Aprovacao aprovacao = new Aprovacao(pasta);
        ReciboComRelogio recibo = new ReciboComRelogio();
        String primeira = recibo.render("Ana", 12345);
        Console.say("execução 1: %s", aprovacao.verificar("recibo", primeira));
        aprovacao.aprovar("recibo");
        Console.say("aprovado pela pessoa. Execução 2 do mesmo código:");
        Console.say("execução 2: %s", aprovacao.verificar("recibo", recibo.render("Ana", 12345)));
        Console.say("o teste quebra sem ninguém ter mudado nada: a data e o id são outros a cada execução.");
    }

    private static void cenario2ComLimpeza() throws IOException {
        Console.title("2. Depois: relógio e id injetados, e a limpeza antes da comparação");
        Path pasta = pastaTemporaria();
        Aprovacao aprovacao = new Aprovacao(pasta);
        AtomicInteger seq = new AtomicInteger(1);
        Recibo recibo = new Recibo(relogioFixo(), () -> String.format("%08d-0000-0000-0000-000000000001", seq.getAndIncrement()));
        String texto = Scrubber.limpar(recibo.render("Ana", 12345));
        Console.say("texto aprovável, com a data e o id trocados pelos marcadores:");
        texto.lines().forEach(l -> Console.say("  %s", l));
        Console.say("execução 1: %s", aprovacao.verificar("recibo", texto));
        aprovacao.aprovar("recibo");
        String texto2 = Scrubber.limpar(recibo.render("Ana", 12345));
        Console.say("execução 2 (outro id, mesmo texto depois da limpeza): %s", aprovacao.verificar("recibo", texto2));
    }

    private static void cenario3MudancaIntencional() throws IOException {
        Console.title("3. Mudança intencional: o diff aparece, e a pessoa decide aprovar ou corrigir");
        Path pasta = pastaTemporaria();
        Aprovacao aprovacao = new Aprovacao(pasta);
        AtomicInteger seq = new AtomicInteger(1);
        Recibo recibo = new Recibo(relogioFixo(), () -> "<ID>");
        aprovacao.verificar("recibo", Scrubber.limpar(recibo.render("Ana", 12345)));
        aprovacao.aprovar("recibo");
        String comMudanca = Scrubber.limpar(recibo.render("Ana", 12345)).replace("R$ 123,45", "123,45 BRL");
        Console.say("execução com o formato de moeda mudado: %s", aprovacao.verificar("recibo", comMudanca));
        aprovacao.diff("recibo").forEach(d -> Console.say("  · %s", d));
        aprovacao.aprovar("recibo");
        Console.say("a pessoa revisou e aprovou a mudança: próxima execução %s",
                aprovacao.verificar("recibo", comMudanca));
    }

    private AprovacaoDemo() {
    }
}
