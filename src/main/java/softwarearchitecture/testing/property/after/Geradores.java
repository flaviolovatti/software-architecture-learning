package softwarearchitecture.testing.property.after;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Geradores prontos: lista ordenada de inteiros e o par de listas que o merge recebe. */
public final class Geradores {

    private Geradores() {
    }

    public record Par(List<Integer> a, List<Integer> b) {
    }

    // <region geradores>
    public static Gerador<List<Integer>> listaOrdenada(int tamanhoMax, int valorMax) {
        return new Gerador<>() {
            public List<Integer> gerar(Random r) {
                List<Integer> l = new ArrayList<>();
                for (int k = r.nextInt(tamanhoMax + 1); k > 0; k--) l.add(r.nextInt(valorMax + 1));
                Collections.sort(l);
                return l;
            }

            public List<List<Integer>> encolher(List<Integer> v) {
                List<List<Integer>> out = new ArrayList<>();
                for (int k = 0; k < v.size(); k++) {          // tira um elemento
                    List<Integer> menor = new ArrayList<>(v);
                    menor.remove(k);
                    out.add(menor);
                }
                for (int k = 0; k < v.size(); k++) {          // aproxima um valor de zero
                    if (v.get(k) > 0) {
                        List<Integer> menor = new ArrayList<>(v);
                        menor.set(k, v.get(k) / 2);
                        Collections.sort(menor);
                        out.add(menor);
                    }
                }
                return out;
            }
        };
    }

    public static Gerador<Par> par(Gerador<List<Integer>> g) {
        return new Gerador<>() {
            public Par gerar(Random r) {
                return new Par(g.gerar(r), g.gerar(r));
            }

            public List<Par> encolher(Par p) {
                List<Par> out = new ArrayList<>();
                g.encolher(p.a()).forEach(a -> out.add(new Par(a, p.b())));
                g.encolher(p.b()).forEach(b -> out.add(new Par(p.a(), b)));
                return out;
            }
        };
    }
    // </region>
}
