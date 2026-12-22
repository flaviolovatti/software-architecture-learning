package softwarearchitecture.connectivity.simulator;

/**
 * O que a plataforma manda ao banco.
 *
 * @param referencia o identificador nosso da transferência, que o banco devolve na consulta e no arquivo
 * @param chave      chave de idempotência para o banco, ou {@code null} quando não se manda nenhuma
 */
public record PedidoDeTransferencia(String referencia, String destino, long centavos, Operacao operacao, String chave) {

    public PedidoDeTransferencia comChave(String novaChave) {
        return new PedidoDeTransferencia(referencia, destino, centavos, operacao, novaChave);
    }
}
