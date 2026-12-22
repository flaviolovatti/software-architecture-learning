package softwarearchitecture.architecture.c4.before.contabilidade;

/** O livro-razão da contabilidade. Antes, os pedidos chamavam isto diretamente. */
public final class Livro {

    public void lancar(String pedido, long centavos) {
        System.out.println("  lançado: " + pedido + " " + centavos);
    }
}
