package softwarearchitecture.architecture.events.after;

import softwarearchitecture.architecture.events.Broker;
import softwarearchitecture.architecture.events.Fluxo.Servicos;

/**
 * Os participantes da saga. Cada um ouve só os próprios comandos e responde com um evento. Nenhum conhece os outros
 * nem a ordem dos passos: o estoque não sabe que depois vem a cobrança.
 */
final class Participantes {

    private Participantes() {
    }

    // <region participantes>
    static void ligar(Servicos s) {
        Broker b = s.broker();
        b.assinar("Estoque", "ReservarEstoque", m -> {
            String recusa = s.estoque().reservar(m.pedido());
            b.publicar("Estoque", recusa == null ? "EstoqueReservado" : "EstoqueEsgotado", m.pedido(), recusa);
        });
        b.assinar("Estoque", "LiberarEstoque", m -> {
            s.estoque().liberar(m.pedido().id());
            b.publicar("Estoque", "EstoqueLiberado", m.pedido(), null);
        });
        b.assinar("Pagamento", "Cobrar", m -> {
            String recusa = s.pagamento().cobrar(m.pedido());
            b.publicar("Pagamento", recusa == null ? "PagamentoAprovado" : "PagamentoRecusado", m.pedido(), recusa);
        });
        b.assinar("Pagamento", "Estornar", m -> {
            s.pagamento().estornar(m.pedido().id());
            b.publicar("Pagamento", "PagamentoEstornado", m.pedido(), null);
        });
        b.assinar("Entrega", "Despachar", m -> {
            String recusa = s.entrega().despachar(m.pedido());
            b.publicar("Entrega", recusa == null ? "PedidoDespachado" : "EntregaRecusada", m.pedido(), recusa);
        });
    }
    // </region>
}
