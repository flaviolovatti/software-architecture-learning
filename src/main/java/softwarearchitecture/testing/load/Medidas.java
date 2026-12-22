package softwarearchitecture.testing.load;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * O que um teste de carga mede: quantos pedidos saíram, quantos foram concluídos no prazo e com que latência,
 * quantos o cliente perdeu. Tudo por segundo, para medir um degrau da rampa ou o período de um incidente.
 * A latência é em segundos inteiros, a granularidade do modelo do exemplo 17.
 */
public final class Medidas {

    private final int[] enviados;
    private final int[] concluidos;
    private final int[] perdidos;
    private final List<List<Integer>> latencias = new ArrayList<>();

    public Medidas(int segundos) {
        enviados = new int[segundos];
        concluidos = new int[segundos];
        perdidos = new int[segundos];
        for (int i = 0; i < segundos; i++) {
            latencias.add(new ArrayList<>());
        }
    }

    public void enviado(long t) {
        enviados[(int) t]++;
    }

    public void concluido(long t, int latencia) {
        concluidos[(int) t]++;
        latencias.get((int) t).add(latencia);
    }

    public void perdido(long t) {
        perdidos[(int) t]++;
    }

    public int enviados(int de, int ate) {
        return Arrays.stream(enviados, de, ate).sum();
    }

    public int concluidos(int de, int ate) {
        return Arrays.stream(concluidos, de, ate).sum();
    }

    public int perdidos(int de, int ate) {
        return Arrays.stream(perdidos, de, ate).sum();
    }

    // <region percentil>
    /** A latência no percentil {@code p} (0 a 100) dos pedidos concluídos entre {@code de} e {@code ate}. */
    public int percentil(int de, int ate, double p) {
        int[] todas = ordenadas(de, ate);
        if (todas.length == 0) {
            return 0;
        }
        int i = (int) Math.ceil(p / 100 * todas.length) - 1;
        return todas[Math.max(0, Math.min(todas.length - 1, i))];
    }
    // </region>

    public double media(int de, int ate) {
        return Arrays.stream(ordenadas(de, ate)).average().orElse(0);
    }

    /** Quantas latências caem em cada faixa: [limites[i-1] + 1, limites[i]]. */
    public int[] histograma(int de, int ate, int... limites) {
        int[] contagem = new int[limites.length];
        for (int l : ordenadas(de, ate)) {
            for (int i = 0; i < limites.length; i++) {
                if (l <= limites[i]) {
                    contagem[i]++;
                    break;
                }
            }
        }
        return contagem;
    }

    private int[] ordenadas(int de, int ate) {
        return latencias.subList(de, ate).stream().flatMap(List::stream).mapToInt(Integer::intValue).sorted().toArray();
    }
}
