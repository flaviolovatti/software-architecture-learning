package softwarearchitecture.testing.characterization;

import softwarearchitecture.common.Console;
import softwarearchitecture.testing.characterization.after.Entrada;
import softwarearchitecture.testing.characterization.after.Frete;
import softwarearchitecture.testing.characterization.after.FreteComHistorico;
import softwarearchitecture.testing.characterization.after.GoldenMaster;
import softwarearchitecture.testing.characterization.before.FreteLegado;

import java.util.List;
import java.util.Optional;

/**
 * Characterization tests: antes de mexer num legado sem testes, grave o que ele faz hoje, em todas as entradas
 * relevantes. Depois, refatore e veja cada diferença. Cada uma vira uma decisão explícita, não um acidente.
 */
public final class CaracterizacaoDemo {

    public static void main(String[] args) {
        cenario1Golden();
        cenario2ReescritaLimpa();
        cenario3ReescritaComHistorico();
    }

    /** O golden grava o valor legível: o frete em R$, ou "sem entrega" no lugar do sinal -1 do legado. */
    private static String linhaLegado(Entrada e) {
        long centavos = new FreteLegado().calcular(e.peso(), e.uf(), e.cupom());
        return centavos == -1 ? SEM_ENTREGA : Console.brl(centavos);
    }

    private static String linhaOptional(Optional<Long> r) {
        return r.map(Console::brl).orElse(SEM_ENTREGA);   // o vazio do código novo e o -1 do legado viram o mesmo texto
    }

    private static final String SEM_ENTREGA = "sem entrega";

    private static void cenario1Golden() {
        Console.title("1. Gravar o golden master: o que o legado faz hoje, sem julgamento");
        List<Entrada> grade = GoldenMaster.grade();
        List<String> golden = GoldenMaster.gravar(e -> linhaLegado(e), grade);
        Console.say("entradas cobertas: %d (pesos de 0,5 a 31 kg × 5 UFs × 5 cupons)", grade.size());
        Console.say("exemplo de linha gravada: %s", golden.get(40));
        Console.say("nada mudou ainda: o golden registra o comportamento atual, inclusive o que parece errado.");
    }

    private static void cenario2ReescritaLimpa() {
        Console.title("2. Reescrita limpa: o teste de caracterização aponta cada diferença");
        List<Entrada> grade = GoldenMaster.grade();
        Frete limpo = new Frete();
        int descontoEscondido = 0, cupomComCaixa = 0, arredondamento = 0, total = 0;
        for (Entrada e : grade) {
            String legado = linhaLegado(e);
            String novo = linhaOptional(limpo.calcular(e));
            if (legado.equals(novo)) continue;
            total++;
            if (e.uf().equals("SP") && e.peso() >= 3 && e.peso() < 3.5) descontoEscondido++;
            else if (e.cupom() != null && !e.cupom().equals("FRETE10") && e.cupom().trim().equalsIgnoreCase("frete10")) cupomComCaixa++;
            else arredondamento++;
            if (total <= 2) Console.say("  · %s -> legado %s, reescrita %s", e, legado, novo);
        }
        Console.say("diferenças entre o legado e a reescrita limpa: %d de %d entradas", total, grade.size());
        Console.say("  desconto escondido na faixa de 3 kg (SP): %d", descontoEscondido);
        Console.say("  cupom que o legado aceita em qualquer caixa: %d", cupomComCaixa);
        Console.say("  truncagem do legado × arredondamento da reescrita: %d", arredondamento);
        Console.say("cada grupo é uma decisão de negócio: manter, corrigir ou documentar. O teste não decide por você.");
    }

    private static void cenario3ReescritaComHistorico() {
        Console.title("3. Reescrita com histórico: o comportamento herdado vira código com nome");
        List<Entrada> grade = GoldenMaster.grade();
        List<String> golden = GoldenMaster.gravar(e -> linhaLegado(e), grade);
        FreteComHistorico comHistorico = new FreteComHistorico();
        List<String> atual = GoldenMaster.gravar(e -> linhaOptional(comHistorico.calcular(e)), grade);
        List<String> difs = GoldenMaster.diferencas(golden, atual);
        Console.say("diferenças com a reescrita que preserva o histórico: %d", difs.size());
        Console.say("o golden continua verde: a reescrita é equivalente ao legado em todas as entradas da grade.");
        Console.say("o que mudou é a leitura: o desconto e o cupom agora têm nome, e o time pode decidir removê-los depois, com um teste que muda de propósito.");
    }

    private CaracterizacaoDemo() {
    }
}
