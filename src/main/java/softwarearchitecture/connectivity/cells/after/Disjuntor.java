package softwarearchitecture.connectivity.cells.after;

/**
 * Um disjuntor por banco, em cada célula. Com pelo menos 20 respostas nos últimos 10 s e metade delas sem resposta
 * do banco, abre por 10 s: nada sai, e os pedidos esperam na fila. Depois, deixa passar 3 sondas; se as 3 voltam,
 * fecha. Erros nossos não contam: o banco não tem culpa deles.
 */
final class Disjuntor {

    enum Estado { FECHADO, ABERTO, MEIO_ABERTO }

    private static final int MINIMO = 20;
    private static final int ABERTO_POR = 10;
    private static final int SONDAS = 3;

    private final Janela janela = new Janela(10);
    private Estado estado = Estado.FECHADO;
    private long abertoAte;
    private int sondasEmVoo;
    private boolean sondasEnviadas;
    private int aberturas;

    // <region disjuntor>
    /** Quantas chamadas podem sair agora. */
    int permite(long agora) {
        if (estado == Estado.ABERTO && agora >= abertoAte) {
            estado = Estado.MEIO_ABERTO;
            sondasEnviadas = false;
        }
        return switch (estado) {
            case FECHADO -> Integer.MAX_VALUE;
            case ABERTO -> 0;
            case MEIO_ABERTO -> sondasEnviadas ? 0 : SONDAS;
        };
    }

    void enviadas(int quantas) {
        if (estado == Estado.MEIO_ABERTO && quantas > 0) {
            sondasEnviadas = true;
            sondasEmVoo = quantas;
        }
    }

    void resultado(boolean atendida, long agora) {
        switch (estado) {
            case ABERTO -> { }                                  // respostas atrasadas de antes de abrir
            case MEIO_ABERTO -> {
                if (!atendida) {
                    abrir(agora);
                } else if (--sondasEmVoo == 0) {
                    estado = Estado.FECHADO;
                    janela.limpar();
                }
            }
            case FECHADO -> {
                janela.registrar(agora, !atendida);
                int total = janela.total(agora);
                if (total >= MINIMO && janela.marcados(agora) * 2 >= total) {
                    abrir(agora);
                }
            }
        }
    }
    // </region>

    private void abrir(long agora) {
        estado = Estado.ABERTO;
        abertoAte = agora + ABERTO_POR;
        aberturas++;
    }

    Estado estado() {
        return estado;
    }

    int aberturas() {
        return aberturas;
    }
}
