package softwarearchitecture.architecture.c4.after.contabilidade;

/** O contêiner de contabilidade: reage aos eventos de pedido concluído. */
public final class Livro {

    private final StringBuilder lancamentos = new StringBuilder();

    public void aoConcluirPedido(String evento) {
        lancamentos.append(evento).append(';');
    }

    public String lancamentos() {
        return lancamentos.toString();
    }
}
