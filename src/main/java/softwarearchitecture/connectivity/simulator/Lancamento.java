package softwarearchitecture.connectivity.simulator;

/**
 * Um lançamento que o banco de fato fez numa conta da plataforma: a verdade que o arquivo de retorno descreve.
 * O NSU é o número único que o banco dá a cada lançamento.
 */
public record Lancamento(long nsu, String conta, long centavos, Tipo tipo) {

    public enum Tipo {
        CREDITO,
        DEVOLUCAO,
        /** Um produto novo do banco, que passou a sair no arquivo com um código que ninguém avisou. */
        CREDITO_AGENDADO
    }

    public Lancamento comTipo(Tipo outro) {
        return new Lancamento(nsu, conta, centavos, outro);
    }

    public Lancamento comValor(long outro) {
        return new Lancamento(nsu, conta, outro, tipo);
    }
}
