package softwarearchitecture.architecture.eventstorming;

import softwarearchitecture.architecture.eventstorming.after.Mapa;
import softwarearchitecture.common.Console;

import static softwarearchitecture.architecture.eventstorming.after.Mapa.Tipo.AGREGADO;
import static softwarearchitecture.architecture.eventstorming.after.Mapa.Tipo.COMANDO;
import static softwarearchitecture.architecture.eventstorming.after.Mapa.Tipo.EVENTO;
import static softwarearchitecture.architecture.eventstorming.after.Mapa.Tipo.EXTERNO;

/**
 * Event storming: a sala desenha eventos de domínio em ordem de tempo, depois comandos, agregados e políticas.
 * O mapa resultante é um modelo: a análise encontra o que a sala deixou em aberto e sugere onde caem as fronteiras.
 */
public final class EventStormingDemo {

    public static void main(String[] args) {
        cenario1MapaDaSala();
        cenario2PontosQuentes();
        cenario3Corrigido();
    }

    /** Loja online: pedido, estoque, pagamento e entrega. */
    private static Mapa mapaDaSala() {
        Mapa m = new Mapa();
        m.adicionar(EXTERNO, "Gateway de pagamento");
        m.adicionar(AGREGADO, "Pedido");
        m.adicionar(AGREGADO, "Estoque");
        m.adicionar(AGREGADO, "Pagamento");
        m.adicionar(EVENTO, "PedidoFeito");
        m.adicionar(EVENTO, "PagamentoAprovado");
        m.adicionar(EVENTO, "EntregaAtrasada");
        m.adicionar(COMANDO, "ReservarEstoque");
        m.adicionar(COMANDO, "CobrarPedido");
        m.adicionar(COMANDO, "CancelarPedido");
        m.emite("Pedido", "PedidoFeito");
        m.emite("Gateway de pagamento", "PagamentoAprovado");
        m.politica("Quando PedidoFeito, reservar estoque", true);
        m.dispara("PedidoFeito", "Quando PedidoFeito, reservar estoque");
        m.chama("Quando PedidoFeito, reservar estoque", "ReservarEstoque");
        m.tratadoPor("ReservarEstoque", "Estoque");
        m.tratadoPor("CobrarPedido", "Pagamento");
        m.tratadoPor("CancelarPedido", "Pedido");
        m.tratadoPor("CancelarPedido", "Pagamento");
        m.politica("Quando PagamentoAprovado, liberar pedido", false);
        m.dispara("PagamentoAprovado", "Quando PagamentoAprovado, liberar pedido");
        return m;
    }

    private static void cenario1MapaDaSala() {
        Console.title("1. O mapa da sala: eventos, comandos, agregados, políticas e um sistema externo");
        Mapa m = mapaDaSala();
        Console.say("eventos: PedidoFeito, PagamentoAprovado, EntregaAtrasada · comandos: ReservarEstoque, CobrarPedido, CancelarPedido");
        Console.say("agregados: Pedido, Estoque, Pagamento · sistema externo: Gateway de pagamento");
        Console.say("a sala terminou com o mapa desenhado. Os problemas só aparecem quando alguém confere as setas.");
        Console.say("contextos antes da análise: %s", m.contextosSugeridos().size());
    }

    private static void cenario2PontosQuentes() {
        Console.title("2. Pontos quentes: o que a sala deixou em aberto");
        Mapa m = mapaDaSala();
        m.pontosQuentes().forEach(a -> Console.say("  · %s: %s", a.tipo(), a.detalhe()));
        Console.say("EntregaAtrasada não tem produtor: alguém vai reagir a um evento que nunca acontece.");
        Console.say("CancelarPedido tem dois donos: quem cancela o pedido, e quem estorna o pagamento?");
        Console.say("contextos sugeridos: %s", m.contextosSugeridos());
    }

    /** O mapa depois da sala: Entrega ganha o produtor, o cancelamento é dividido e o estorno vira comando do pagamento. */
    private static Mapa mapaCorrigido() {
        Mapa m = new Mapa();
        m.adicionar(EXTERNO, "Gateway de pagamento");
        m.adicionar(AGREGADO, "Pedido");
        m.adicionar(AGREGADO, "Estoque");
        m.adicionar(AGREGADO, "Pagamento");
        m.adicionar(AGREGADO, "Entrega");
        m.adicionar(EVENTO, "PedidoFeito");
        m.adicionar(EVENTO, "PedidoCancelado");
        m.adicionar(EVENTO, "PagamentoAprovado");
        m.adicionar(EVENTO, "EntregaAtrasada");
        m.adicionar(COMANDO, "ReservarEstoque");
        m.adicionar(COMANDO, "CobrarPedido");
        m.adicionar(COMANDO, "CancelarPedido");
        m.adicionar(COMANDO, "EstornarPagamento");
        m.emite("Pedido", "PedidoFeito");
        m.emite("Pedido", "PedidoCancelado");
        m.emite("Gateway de pagamento", "PagamentoAprovado");
        m.emite("Entrega", "EntregaAtrasada");
        m.politica("Quando PedidoFeito, reservar estoque", true);
        m.dispara("PedidoFeito", "Quando PedidoFeito, reservar estoque");
        m.chama("Quando PedidoFeito, reservar estoque", "ReservarEstoque");
        m.tratadoPor("ReservarEstoque", "Estoque");
        m.tratadoPor("CobrarPedido", "Pagamento");
        m.tratadoPor("CancelarPedido", "Pedido");
        m.politica("Quando PedidoCancelado, estornar pagamento", false);
        m.dispara("PedidoCancelado", "Quando PedidoCancelado, estornar pagamento");
        m.chama("Quando PedidoCancelado, estornar pagamento", "EstornarPagamento");
        m.tratadoPor("EstornarPagamento", "Pagamento");
        m.politica("Quando PagamentoAprovado, liberar pedido", false);
        m.dispara("PagamentoAprovado", "Quando PagamentoAprovado, liberar pedido");
        return m;
    }

    private static void cenario3Corrigido() {
        Console.title("3. Corrigido na própria sala: cada ponto quente vira um desenho novo");
        Mapa m = mapaCorrigido();
        Console.say("pontos quentes depois da correção: %d", m.pontosQuentes().size());
        Console.say("contextos sugeridos: %s", m.contextosSugeridos());
        Console.say("Pedido e Estoque ficam juntos porque a reserva é síncrona. Pagamento, Entrega e o cancelamento se falam por evento, então ficam separados.");
    }

    private EventStormingDemo() {
    }
}
