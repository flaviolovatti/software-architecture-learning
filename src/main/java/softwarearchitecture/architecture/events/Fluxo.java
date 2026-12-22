package softwarearchitecture.architecture.events;

import java.util.List;

/** Uma forma de ligar os serviços para levar um pedido do começo ao fim. */
public interface Fluxo {

    /** Os serviços que este fluxo liga. */
    record Servicos(Broker broker, Estoque estoque, Pagamento pagamento, Entrega entrega, Notificacoes notificacoes) {
    }

    @FunctionalInterface
    interface Fabrica {
        Fluxo criar(Servicos servicos);
    }

    void criar(Pedido p);

    /** Um segundo passou. */
    void segundo(long agora);

    /** O que o painel da empresa diz do pedido: concluído, cancelado ou uma etapa no meio. */
    String status(long pedido);

    /** O que o serviço de pedidos sabe contar sobre o pedido, sem abrir o log dos outros. */
    List<String> historia(long pedido);
}
