package softwarearchitecture.connectivity.cells.after;

/** Contagens dos últimos N segundos: quantos eventos, e quantos deles marcados (falha, erro nosso). */
final class Janela {

    private final int segundos;
    private final long[] segundo;
    private final int[] total;
    private final int[] marcados;

    Janela(int segundos) {
        this.segundos = segundos;
        this.segundo = new long[segundos];
        this.total = new int[segundos];
        this.marcados = new int[segundos];
        limpar();
    }

    void registrar(long agora, boolean marcado) {
        int i = (int) (agora % segundos);
        if (segundo[i] != agora) {
            segundo[i] = agora;
            total[i] = 0;
            marcados[i] = 0;
        }
        total[i]++;
        if (marcado) {
            marcados[i]++;
        }
    }

    int total(long agora) {
        int soma = 0;
        for (int i = 0; i < segundos; i++) {
            soma += agora - segundo[i] < segundos ? total[i] : 0;
        }
        return soma;
    }

    int marcados(long agora) {
        int soma = 0;
        for (int i = 0; i < segundos; i++) {
            soma += agora - segundo[i] < segundos ? marcados[i] : 0;
        }
        return soma;
    }

    void limpar() {
        java.util.Arrays.fill(segundo, Long.MIN_VALUE / 2);
    }
}
