package softwarearchitecture.architecture.aggregate;

import softwarearchitecture.architecture.aggregate.Simulacao.Candidato;
import softwarearchitecture.architecture.aggregate.Simulacao.Resultado;
import softwarearchitecture.architecture.aggregate.after.Ingresso;
import softwarearchitecture.architecture.aggregate.after.LimitePorCpf;
import softwarearchitecture.architecture.aggregate.before.Show;
import softwarearchitecture.common.Console;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * DDD tático: onde traçar a fronteira do agregado. Quatro regras de um show, três fronteiras candidatas
 * (o show, o setor, o ingresso) e a mesma carga de 48 pedidos simultâneos contra cada uma. Cenários:
 * o inventário das regras, as três fronteiras sob carga, o que fica para depois e a decisão registrada.
 */
public final class AggregateDemo {

    public static void main(String[] args) {
        cenario1Inventario();
        Resultado[] r = cenario2TresFronteiras();
        cenario3ForaDaTransacao();
        cenario4Decisao(r);
    }

    private static void cenario1Inventario() {
        Console.title("1. As regras do show, e quando cada uma precisa estar certa");
        Console.say("show: %s · %d lugares · cota de meia %d (40%%)", Carga.SETORES, Carga.capacidadeTotal(), Carga.cotaDeMeia());
        Console.say("%-4s %-34s %-24s %-38s %s", "", "regra", "olha para", "se quebrar", "precisa estar certa");
        Console.say("%-4s %-34s %-24s %-38s %s", "R1", "lugar no setor", "um setor", "alguém sem lugar na porta", "no instante");
        Console.say("%-4s %-34s %-24s %-38s %s", "R2", "no máximo 4 ingressos por CPF", "todos os setores do CPF", "cambista com 6; cancela e reembolsa", "pode corrigir depois");
        Console.say("%-4s %-34s %-24s %-38s %s", "R3", "cota de meia-entrada (40%)", "o show inteiro", "desconto a mais para a produtora", "pode corrigir depois");
        Console.say("%-4s %-34s %-24s %-38s %s", "R4", "reembolso até 48 h antes", "um ingresso", "reembolso indevido", "no instante, sem disputa");
        LocalDateTime show = LocalDateTime.of(2026, 12, 31, 22, 0);
        Ingresso i = new Ingresso("pista#1", "pista");
        i.vender("cpf-1", false);
        try {
            i.reembolsar(LocalDateTime.of(2026, 12, 30, 12, 0), show);
        } catch (RegraViolada e) {
            Console.say("R4 no ingresso: pedido em 30/12 12:00 para o show de 31/12 22:00 → %s", e.getMessage());
        }
        Console.say("A fronteira não sai do diagrama de tabelas: sai desta última coluna.");
    }

    private static Resultado[] cenario2TresFronteiras() {
        Console.title("2. Três fronteiras, a mesma carga: 48 pedidos, 6 por instante");
        List<Compra> pedidos = Carga.pedidos();
        Candidato[] cands = {new Simulacao.PorShow(), new Simulacao.PorSetor(), new Simulacao.PorIngresso()};
        Resultado[] rs = new Resultado[3];
        Console.say("%-18s %-13s %7s %9s %7s %9s %-18s %s", "agregado", "na transação", "rodadas", "conflitos", "vendas", "ingressos",
                "recusas", "transações c/ 2+ agregados");
        for (int k = 0; k < 3; k++) {
            Resultado r = Simulacao.rodar(cands[k], pedidos, Carga.POR_RODADA);
            rs[k] = r;
            Console.say("%-18s %-13s %7d %9d %7d %9d %-18s %d", r.nome(), r.naTransacao(), r.rodadas(), r.conflitos(), r.vendas(),
                    r.ingressos(), r.recusas(), r.multiAgregado());
        }
        Console.section("Regras quebradas ao fim da carga, antes de qualquer correção");
        for (Resultado r : rs) {
            Map<String, Integer> porCpf = new TreeMap<>();
            r.gravadas().forEach(c -> porCpf.merge(c.cpf(), c.qtd(), Integer::sum));
            Map<String, Integer> acima = new TreeMap<>();
            porCpf.forEach((cpf, n) -> {
                if (n > Show.MAXIMO_POR_CPF) acima.put(cpf, n);
            });
            Console.say("%-18s R2: %-34s R3: %d meias para cota de %d", r.nome(), acima.isEmpty() ? "nenhum CPF acima de 4" : acima,
                    r.meias(), Carga.cotaDeMeia());
        }
        Console.say("A confere tudo e por isso grava uma compra por instante: %d conflitos para %d vendas.", rs[0].conflitos(), rs[0].vendas());
        Console.say("C quase não conflita, mas %d de %d compras gravam mais de um agregado na mesma transação.", rs[2].multiAgregado(), rs[2].vendas());
        return rs;
    }

    private static void cenario3ForaDaTransacao() {
        Console.title("3. Fronteira no setor: o que fica fora da transação vira política");
        Simulacao.PorSetor setor = new Simulacao.PorSetor();
        Resultado r = Simulacao.rodar(setor, Carga.pedidos(), Carga.POR_RODADA);
        Console.section("R2 · limite por CPF: a política lê as compras gravadas e compensa");
        List<Compra> cancelar = new LimitePorCpf(Show.MAXIMO_POR_CPF).excedentes(r.gravadas());
        for (Compra c : cancelar) {
            setor.cancelar(c);
            Console.say("compra #%d de %s (%d em %s) cancelada e reembolsada", c.n(), c.cpf(), c.qtd(), c.setor());
        }
        Map<String, Integer> porCpf = new HashMap<>();
        r.gravadas().stream().filter(c -> !cancelar.contains(c)).forEach(c -> porCpf.merge(c.cpf(), c.qtd(), Integer::sum));
        int maior = porCpf.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        Console.say("depois da compensação: maior quantidade por CPF = %d", maior);
        Console.section("R3 · cota de meia: a projeção fecha a cota, com atraso de um instante");
        int excesso = r.meias() - Carga.cotaDeMeia();
        Console.say("%d meias gravadas para cota de %d: %d acima, vendida(s) no mesmo instante em setores diferentes",
                r.meias(), Carga.cotaDeMeia(), excesso);
        Console.say("no instante seguinte a projeção já vê a cota cheia e recusa: %d pedidos de meia recusados por R3", r.recusas().getOrDefault("R3", 0));
        Console.say("Nada disso foi de graça: é um processo (política, compensação, reembolso) no lugar de um if.");
    }

    private static void cenario4Decisao(Resultado[] r) {
        Console.title("4. A decisão, registrada como ADR");
        Console.say("ADR 014 · Fronteira do agregado na venda de ingressos");
        Console.say("Status: aceita");
        Console.say("Contexto: 4 regras (R1 a R4). Só R1 e R4 precisam estar certas no instante; R4 não disputa com ninguém.");
        Console.say("Decisão: agregado = Setor (R1 na transação). Ingresso é entidade de Setor e guarda R4.");
        Console.say("         R2 por política com compensação (cancelar e reembolsar o excesso).");
        Console.say("         R3 por projeção; aceito estourar a cota em até 1 instante de vendas.");
        Console.say("Medido na carga de teste: %d conflitos em B contra %d em A; %d compra(s) compensada(s); %d meia(s) acima da cota.",
                r[1].conflitos(), r[0].conflitos(),
                new LimitePorCpf(Show.MAXIMO_POR_CPF).excedentes(r[1].gravadas()).size(), r[1].meias() - Carga.cotaDeMeia());
        Console.say("Rejeitadas: A (%d rodadas para 48 pedidos, conflito em tudo); C (%d de %d compras com 2+ agregados por transação).",
                r[0].rodadas(), r[2].multiAgregado(), r[2].vendas());
        Console.say("Revisitar se: estourar a cota de meia deixar de ser aceitável (R3 passa a precisar do instante),");
        Console.say("              ou um setor sozinho virar ponto de disputa (show da virada: fila por setor ou reserva com prazo).");
    }

    private AggregateDemo() {
    }
}
