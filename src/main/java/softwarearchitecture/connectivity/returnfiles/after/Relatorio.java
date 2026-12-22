package softwarearchitecture.connectivity.returnfiles.after;

/** O que a importação fez com um arquivo. */
public record Relatorio(String arquivo, Situacao situacao, String motivo,
                        int aplicados, int jaAplicados, int conflitos, int emQuarentena) {

    public enum Situacao {
        IMPORTADO,
        REPETIDO,
        RECUSADO
    }

    static Relatorio repetido(String arquivo) {
        return new Relatorio(arquivo, Situacao.REPETIDO, "mesmo conteúdo de um arquivo já importado", 0, 0, 0, 0);
    }

    static Relatorio recusado(String arquivo, String motivo) {
        return new Relatorio(arquivo, Situacao.RECUSADO, motivo, 0, 0, 0, 0);
    }

    @Override
    public String toString() {
        if (situacao != Situacao.IMPORTADO) {
            return arquivo + ": " + (situacao == Situacao.REPETIDO ? "repetido" : "recusado") + " (" + motivo + ")";
        }
        StringBuilder s = new StringBuilder(arquivo + ": " + aplicados + " aplicados");
        if (jaAplicados > 0) {
            s.append(", ").append(jaAplicados).append(" já aplicados");
        }
        if (conflitos > 0) {
            s.append(", ").append(conflitos).append(conflitos == 1 ? " conflito" : " conflitos").append(" para análise");
        }
        if (emQuarentena > 0) {
            s.append(", ").append(emQuarentena).append(" em quarentena");
        }
        return s.toString();
    }
}
