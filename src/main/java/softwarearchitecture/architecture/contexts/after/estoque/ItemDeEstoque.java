package softwarearchitecture.architecture.contexts.after.estoque;

/** Contexto do Estoque: o que importa é saldo e se aceita encomenda. Não existe "sinopse" nem "frete" aqui. */
public final class ItemDeEstoque {
    private final String sku;
    private int saldo;
    private final boolean aceitaEncomenda;

    public ItemDeEstoque(String sku, int saldo, boolean aceitaEncomenda) {
        this.sku = sku;
        this.saldo = saldo;
        this.aceitaEncomenda = aceitaEncomenda;
    }

    public void baixar(int quantidade) {
        saldo -= quantidade;
    }

    public int saldo() { return saldo; }
    public String sku() { return sku; }
    public boolean podeVender() { return saldo > 0 || aceitaEncomenda; }
}
