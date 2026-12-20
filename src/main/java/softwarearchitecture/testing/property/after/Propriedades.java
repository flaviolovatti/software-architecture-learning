package softwarearchitecture.testing.property.after;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import softwarearchitecture.testing.property.after.Geradores.Par;

/** As propriedades do merge: o que precisa valer para qualquer entrada, sem citar nenhum valor. */
public final class Propriedades {

    private Propriedades() {
    }

    // <region propriedades>
    public static Function<Par, String> doMerge(BiFunction<List<Integer>, List<Integer>, List<Integer>> mesclar) {
        return p -> {
            List<Integer> r = mesclar.apply(p.a(), p.b());

            List<Integer> esperado = new ArrayList<>(p.a());
            esperado.addAll(p.b());
            Collections.sort(esperado);

            if (r.size() != p.a().size() + p.b().size())
                return "o tamanho deveria ser " + (p.a().size() + p.b().size()) + " e foi " + r.size();
            if (!r.equals(esperado))
                return "devia ser " + esperado + " e foi " + r;      // ordenado e com os mesmos elementos
            return null;
        };
    }
    // </region>
}
