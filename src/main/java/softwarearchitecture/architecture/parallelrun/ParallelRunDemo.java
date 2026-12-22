package softwarearchitecture.architecture.parallelrun;

import softwarearchitecture.architecture.parallelrun.after.Dados;
import softwarearchitecture.architecture.parallelrun.after.ExecucaoParalela;
import softwarearchitecture.architecture.parallelrun.after.MotorLegado;
import softwarearchitecture.architecture.parallelrun.after.MotorNovo;
import softwarearchitecture.architecture.parallelrun.after.PortaDeCorte;
import softwarearchitecture.architecture.parallelrun.after.Resultado;
import softwarearchitecture.architecture.parallelrun.after.Rodada;
import softwarearchitecture.architecture.parallelrun.after.Venda;
import softwarearchitecture.architecture.parallelrun.before.PagamentoDireto;
import softwarearchitecture.common.Console;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Parallel run: o motor novo calcula ao lado do legado, sobre os mesmos dados, e o corte só acontece
 * depois de rodadas seguidas sem divergência. Até lá, quem paga é o legado.
 */
public final class ParallelRunDemo {

    public static void main(String[] args) {
        cenario1CorteDireto();
        cenario2PrimeiraRodada();
        cenario3RodadasLimpas();
        cenario4Fonte();
    }

    private static void cenario1CorteDireto() {
        Console.title("1. Antes: o corte direto no dia D, e a conferência fica para depois do pagamento");
        List<Venda> mes = Dados.mes(42);
        Map<String, Long> legado = new MotorLegado().calcular(mes);
        Map<String, Long> novo = new MotorNovo(false).calcular(mes);
        long totalPago = PagamentoDireto.pagar(novo);
        long totalCerto = PagamentoDireto.pagar(legado);
        int diferentes = 0;
        for (String v : legado.keySet()) if (!legado.get(v).equals(novo.get(v))) diferentes++;
        Console.say("vendedores pagos com valor diferente do legado: %d de %d", diferentes, legado.size());
        Console.say("total pago pelo motor novo: %s · total que o legado pagaria: %s", Console.brl(totalPago), Console.brl(totalCerto));
        Console.say("ninguém conferiu antes: o vendedor descobre no extrato, e o dinheiro já saiu.");
    }

    private static void cenario2PrimeiraRodada() {
        Console.title("2. Rodada paralela 1: o motor novo calcula ao lado do legado, sem pagar nada");
        ExecucaoParalela execucao = new ExecucaoParalela(new MotorLegado(), new MotorNovo(false));
        Rodada r1 = execucao.executar(1, Dados.mes(42));
        Console.say("iguais: %d · toleradas (centavos de arredondamento): %d · divergentes: %d",
                r1.iguais(), r1.toleradas(), r1.divergentes());
        r1.divergencias().stream().limit(3).forEach(d -> Console.say("  · %s: legado=%s, novo=%s, diferença=%s",
                d.vendedor(), Console.brl(d.legado()), Console.brl(d.novo()), Console.brl(d.diferenca())));
        Console.say("o padrão das divergências: todas são vendedores com estorno. O motor novo não os subtraiu.");
        Console.say("porta de corte: %s", new PortaDeCorte(3).liberada(List.of(r1)) ? "liberada" : "fechada");
    }

    private static void cenario3RodadasLimpas() {
        Console.title("3. Rodadas 2 a 4: defeito corrigido, o corte só abre depois de três rodadas limpas");
        ExecucaoParalela execucao = new ExecucaoParalela(new MotorLegado(), new MotorNovo(true));
        PortaDeCorte porta = new PortaDeCorte(3);
        List<Rodada> rodadas = new ArrayList<>();
        rodadas.add(new ExecucaoParalela(new MotorLegado(), new MotorNovo(false)).executar(1, Dados.mes(42)));
        long[] sementes = {42, 43, 44};
        for (int i = 0; i < sementes.length; i++) {
            Rodada r = execucao.executar(i + 2, Dados.mes(sementes[i]));
            rodadas.add(r);
            Console.say("rodada %d (mês %d): iguais %d · toleradas %d · divergentes %d · porta: %s",
                    r.numero(), sementes[i], r.iguais(), r.toleradas(), r.divergentes(),
                    porta.liberada(rodadas) ? "liberada" : "fechada");
        }
        Console.say("a tolerância de 1 centavo por linha explica todas as toleradas: arredondamento linha a linha × total.");
    }

    private static void cenario4Fonte() {
        Console.title("4. Depois da porta: a fonte da verdade troca, e o legado fica em paralelo por um fechamento");
        Console.say("durante a execução paralela: quem paga é o legado, o motor novo só calcula e compara.");
        Console.say("depois de liberar: o motor novo paga, o legado segue calculando por mais um fechamento.");
        Console.say("se o novo divergir nesse fechamento, a porta fecha e o pagamento volta para o legado.");
    }

    private ParallelRunDemo() {
    }
}
