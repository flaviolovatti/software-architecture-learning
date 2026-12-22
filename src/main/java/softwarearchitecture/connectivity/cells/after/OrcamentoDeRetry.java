package softwarearchitecture.connectivity.cells.after;

/**
 * Repetições custam fichas. Cada primeira tentativa rende 0,1 ficha, até um teto de 10; cada repetição gasta 1.
 * Na média, as repetições ficam abaixo de 10% das chamadas, por pior que o banco esteja.
 */
final class OrcamentoDeRetry {

    private static final double POR_PEDIDO = 0.1;
    private static final double TETO = 10;

    private double fichas = TETO;
    private int negadas;

    void primeiraTentativa() {
        fichas = Math.min(TETO, fichas + POR_PEDIDO);
    }

    boolean gastar() {
        if (fichas >= 1) {
            fichas -= 1;
            return true;
        }
        negadas++;
        return false;
    }

    int negadas() {
        return negadas;
    }
}
