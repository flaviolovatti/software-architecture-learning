package softwarearchitecture.architecture.events;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Uma loja com 1.000 pedidos, dois por segundo, sobre o broker. Tudo sai de uma semente: os pedidos, quais cartões
 * são recusados, quais CEPs estão fora da área e o atraso de cada mensagem. No fim, a simulação espera o broker
 * esvaziar e compara o que os serviços dizem com o que de fato aconteceu.
 */
public final class Simulacao {

    public static final int PRODUTOS = 10;
    public static final int UNIDADES = 95;

    /** A queda de um serviço: entre {@code de} e {@code ate}, em segundos. */
    public record Queda(String servico, long de, long ate) {
    }

    public record Cenario(long semente, int pedidos, boolean atrasa, Queda queda) {
    }

    /** O que aconteceu com cada pedido, de verdade e segundo o painel. */
    public record Linha(Pedido pedido, boolean despachado, boolean estoquePreso, boolean cobradoSemEntrega,
                        String painel, Long avisadoEm, String aviso) {
        public boolean painelErrado() {
            return !painel.equals(despachado ? "concluído" : "cancelado");
        }
    }

    public record Execucao(List<Linha> linhas, Broker broker, Fluxo fluxo, Pagamento pagamento, long fim) {
    }

    private Simulacao() {
    }

    public static Execucao rodar(Fluxo.Fabrica fabrica, Cenario c) {
        Random random = new Random(c.semente());                        // os pedidos: iguais nas duas versões
        Broker broker = new Broker(new Random(c.semente() * 31 + 7), c.atrasa());
        if (c.queda() != null) {
            broker.foraDoAr(c.queda().servico(), c.queda().de(), c.queda().ate());
        }
        Estoque estoque = new Estoque(PRODUTOS, UNIDADES);
        Pagamento pagamento = new Pagamento();
        Entrega entrega = new Entrega();
        Notificacoes notificacoes = new Notificacoes();
        Fluxo fluxo = fabrica.criar(new Fluxo.Servicos(broker, estoque, pagamento, entrega, notificacoes));
        List<Pedido> pedidos = new ArrayList<>();
        long t = 0;
        for (; pedidos.size() < c.pedidos() || !broker.vazio() || t < (c.pedidos() / 2) + 120; t++) {
            broker.entregar(t);
            for (int k = 0; k < 2 && pedidos.size() < c.pedidos(); k++) {
                Pedido p = new Pedido(pedidos.size() + 1, random.nextInt(PRODUTOS),
                        random.nextDouble() < 0.10, random.nextDouble() < 0.05, t);
                pedidos.add(p);
                fluxo.criar(p);
            }
            fluxo.segundo(t);
        }
        List<Linha> linhas = new ArrayList<>();
        for (Pedido p : pedidos) {
            boolean despachado = entrega.despachado(p.id());
            linhas.add(new Linha(p, despachado, !despachado && estoque.reservado(p.id()),
                    !despachado && pagamento.cobrado(p.id()), fluxo.status(p.id()),
                    notificacoes.quando(p.id()), notificacoes.resultado(p.id())));
        }
        return new Execucao(linhas, broker, fluxo, pagamento, t);
    }
}
