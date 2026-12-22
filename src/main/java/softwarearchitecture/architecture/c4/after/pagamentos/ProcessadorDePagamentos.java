package softwarearchitecture.architecture.c4.after.pagamentos;

/** O contêiner de pagamentos: recebe a cobrança e publica o resultado. Não conhece nenhum outro contêiner. */
public final class ProcessadorDePagamentos {

    public String cobrar(String pedido, long centavos) {
        return "cobrado:" + pedido + ":" + centavos;
    }
}
