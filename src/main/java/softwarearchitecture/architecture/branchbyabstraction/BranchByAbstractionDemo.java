package softwarearchitecture.architecture.branchbyabstraction;

import softwarearchitecture.architecture.branchbyabstraction.after.Checkout;
import softwarearchitecture.architecture.branchbyabstraction.after.Flags;
import softwarearchitecture.architecture.branchbyabstraction.after.Relatorio;
import softwarearchitecture.architecture.branchbyabstraction.after.Roteador;
import softwarearchitecture.architecture.branchbyabstraction.after.legado.MotorLegado;
import softwarearchitecture.architecture.branchbyabstraction.after.novo.MotorNovo;
import softwarearchitecture.architecture.branchbyabstraction.before.CalculoLegado;
import softwarearchitecture.architecture.branchbyabstraction.before.CheckoutAcoplado;
import softwarearchitecture.common.Console;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Branch by Abstraction: trocar um cálculo usado por vários chamadores sem branch de longa duração.
 * A costura entra primeiro, depois o código novo vai para o branch principal atrás de uma flag,
 * e cada chamador muda quando decidir. Para voltar atrás, basta mudar a flag.
 */
public final class BranchByAbstractionDemo {

    public static void main(String[] args) {
        cenario1Costura();
        cenario2CodigoNovoEscondido();
        cenario3LigarPorChamador();
        cenario4VoltarAtras();
        cenario5Remocao();
    }

    /** 1.000 pedidos, alternando skus, quantidades e canais. Os ids são fixos, então a saída se repete. */
    private static List<Pedido> pedidos(int n) {
        String[] skus = {"A", "B", "C"};
        String[] canais = {"loja", "app"};
        List<Pedido> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            out.add(new Pedido("p" + i, skus[i % 3], 1 + i % 5, canais[i % 2]));
        }
        return out;
    }

    private static long diferencas(Predicate<Pedido> igual, List<Pedido> pedidos) {
        return pedidos.stream().filter(p -> !igual.test(p)).count();
    }

    private static void cenario1Costura() {
        Console.title("1. A costura: o cálculo passa a ser chamado por interface, sem mudar o resultado");
        List<Pedido> pedidos = pedidos(1000);
        CheckoutAcoplado antigo = new CheckoutAcoplado();
        Checkout pelaCostura = new Checkout(new MotorLegado());
        long difs = diferencas(p -> antigo.finalizar(p) == pelaCostura.finalizar(p), pedidos);
        Console.say("1.000 pedidos calculados pelo caminho antigo e pela costura: %d diferenças", difs);
        Console.say("o refatoramento é seguro: o comportamento não mudou, só a forma de chamar.");
        Console.say("a chamada antiga ainda existe no código: %s", Console.brl(CalculoLegado.total(pedidos.get(0))));
    }

    private static void cenario2CodigoNovoEscondido() {
        Console.title("2. O código novo entra no branch principal, desligado para todos");
        MotorLegado legado = new MotorLegado();
        MotorNovo novo = new MotorNovo();
        Flags flags = new Flags();
        Roteador roteador = new Roteador("checkout", flags, legado, novo);
        List<Pedido> pedidos = pedidos(1000);
        long usandoONovo = pedidos.stream().filter(p -> Math.floorMod(p.id().hashCode(), 100) < flags.de("checkout")).count();
        Console.say("implementações de cálculo no código: 2 (legado e novo), ambas compiladas no mesmo build");
        Console.say("pedidos que o motor novo calculou em produção: %d de 1.000 (flag em 0%%)", usandoONovo);
        Console.say("o branch não ficou aberto por semanas: o código novo é integrado todo dia.");
        Console.say("um pedido de teste, pelo roteador com a flag desligada: %s", Console.brl(roteador.total(pedidos.get(1))));
    }

    private static void cenario3LigarPorChamador() {
        Console.title("3. Ligar por chamador: o checkout primeiro, o relatório depois");
        MotorLegado legado = new MotorLegado();
        MotorNovo novo = new MotorNovo();
        Flags flags = new Flags();
        Checkout checkout = new Checkout(new Roteador("checkout", flags, legado, novo));
        List<Pedido> pedidos = pedidos(1000);
        for (int pct : new int[]{10, 100}) {
            flags.ligar("checkout", pct);
            long difs = diferencas(p -> checkout.finalizar(p) == legado.total(p), pedidos);
            Console.say("checkout em %3d%%: %d pedidos cobrados diferente do legado (centavos de arredondamento: canal app, produto B, quantidade ímpar)", pct, difs);
        }
        Relatorio relatorio = new Relatorio(new Roteador("relatorio", flags, legado, novo));
        Console.say("relatório: fica em 0%% até o time decidir a regra de arredondamento (faturamento: %s)",
                Console.brl(relatorio.faturamento(pedidos)));
    }

    private static void cenario4VoltarAtras() {
        Console.title("4. Voltar atrás: uma linha, sem redeploy do sistema todo");
        MotorLegado legado = new MotorLegado();
        Flags flags = new Flags();
        Checkout checkout = new Checkout(new Roteador("checkout", flags, legado, new MotorNovo()));
        List<Pedido> pedidos = pedidos(1000);
        flags.ligar("checkout", 0);
        long difs = diferencas(p -> checkout.finalizar(p) == legado.total(p), pedidos);
        Console.say("flag do checkout de volta para 0%%: %d diferenças em relação ao legado", difs);
        Console.say("o que foi feito para voltar foi só mudar a configuração, sem reimplantar nada.");
    }

    private static void cenario5Remocao() {
        Console.title("5. Remoção: quando todos os chamadores estiverem em 100% por um tempo, apaga-se o antigo");
        Console.say("checklist antes de apagar o legado:");
        Console.say("  · checkout e cotação em 100%% por pelo menos 30 dias, sem incidente de preço");
        Console.say("  · relatório com a regra de arredondamento decidida e aplicada");
        Console.say("  · trocar o Roteador pelo MotorNovo nos construtores dos chamadores");
        Console.say("  · apagar MotorLegado, CalculoLegado, Flags e o Roteador");
        Console.say("a costura continua lá. Ela foi o que tornou a troca gradual e reversível.");
    }

    private BranchByAbstractionDemo() {
    }
}
