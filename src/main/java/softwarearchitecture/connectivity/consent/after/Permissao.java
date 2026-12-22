package softwarearchitecture.connectivity.consent.after;

/** O que o cliente autorizou a plataforma a ler, com o código do padrão Open Finance. */
public enum Permissao {
    SALDOS("ACCOUNTS_BALANCES_READ"),
    TRANSACOES("ACCOUNTS_TRANSACTIONS_READ");

    private final String codigo;

    Permissao(String codigo) {
        this.codigo = codigo;
    }

    public String codigo() {
        return codigo;
    }
}
