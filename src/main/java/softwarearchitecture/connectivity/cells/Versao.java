package softwarearchitecture.connectivity.cells;

/**
 * A versão do conector implantada. A v2 tem um defeito: manda o valor no formato errado para o Cerrado, que recusa
 * com 400 antes de fazer qualquer coisa. O erro é nosso, rápido e não adianta repetir.
 */
public enum Versao {
    V1, V2;

    public boolean quebra(String banco) {
        return this == V2 && banco.equals("Cerrado");
    }
}
