package softwarearchitecture.architecture.c4.before.pedidos;

import softwarearchitecture.architecture.c4.after.pagamentos.ProcessadorDePagamentos;
import softwarearchitecture.architecture.c4.before.contabilidade.Livro;

/** Antes: pedidos cobra de forma síncrona e também conhece a contabilidade, e lança direto nela. */
public final class ServicoDePedidos {

    private final ProcessadorDePagamentos pagamentos;
    private final Livro livro;

    public ServicoDePedidos(ProcessadorDePagamentos pagamentos, Livro livro) {
        this.pagamentos = pagamentos;
        this.livro = livro;
    }

    public void concluir(String pedido, long centavos) {
        pagamentos.cobrar(pedido, centavos);
        livro.lancar(pedido, centavos);
    }
}
