package softwarearchitecture.testing.property.after;

import java.util.Random;
import java.util.function.Function;

/** Um mini framework de teste baseado em propriedades: gera casos, acha uma falha e a encolhe até o mínimo. */
public final class Propriedade {

    private Propriedade() {
    }

    public record Resultado<T>(boolean passou, int casosRodados, T primeiroContraexemplo, T contraexemploMinimo,
                               int passosDeEncolhimento, String motivo, long semente) {
    }

    // <region propriedade>
    /** A propriedade devolve null quando vale e uma mensagem quando falha. Exceção também conta como falha. */
    public static <T> Resultado<T> verificar(Gerador<T> g, Function<T, String> propriedade, int casos, long semente) {
        Random r = new Random(semente);
        for (int n = 1; n <= casos; n++) {
            T caso = g.gerar(r);
            String falha = avaliar(propriedade, caso);
            if (falha == null) continue;

            T atual = caso;
            String motivo = falha;
            int passos = 0;
            boolean achou = true;
            while (achou) {                                  // encolhe enquanto algum candidato ainda falha
                achou = false;
                for (T candidato : g.encolher(atual)) {
                    String f = avaliar(propriedade, candidato);
                    if (f != null) {
                        atual = candidato;
                        motivo = f;
                        passos++;
                        achou = true;
                        break;
                    }
                }
            }
            return new Resultado<>(false, n, caso, atual, passos, motivo, semente);
        }
        return new Resultado<>(true, casos, null, null, 0, null, semente);
    }

    private static <T> String avaliar(Function<T, String> p, T caso) {
        try {
            return p.apply(caso);
        } catch (RuntimeException e) {
            return "lançou " + e;
        }
    }
    // </region>
}
