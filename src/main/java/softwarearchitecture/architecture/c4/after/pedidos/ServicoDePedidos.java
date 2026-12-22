package softwarearchitecture.architecture.c4.after.pedidos;

import softwarearchitecture.architecture.c4.after.pagamentos.ProcessadorDePagamentos;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Pedidos cobra de forma síncrona, porque o modelo diz que é assim, e publica o evento de pedido concluído.
 * Quem quiser reagir se inscreve. A contabilidade não é conhecida aqui.
 */
public final class ServicoDePedidos {

    private final ProcessadorDePagamentos pagamentos;
    private final List<Consumer<String>> inscritos = new ArrayList<>();

    public ServicoDePedidos(ProcessadorDePagamentos pagamentos) {
        this.pagamentos = pagamentos;
    }

    public void inscrever(Consumer<String> ouvinte) {
        inscritos.add(ouvinte);
    }

    public void concluir(String pedido, long centavos) {
        pagamentos.cobrar(pedido, centavos);
        inscritos.forEach(o -> o.accept(pedido + ":" + centavos));
    }
}
