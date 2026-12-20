package softwarearchitecture.testing.property.before;

import java.util.ArrayList;
import java.util.List;

/** Junta duas listas já ordenadas numa só (o passo central do merge sort). Tem um bug que quase ninguém acha à mão. */
public final class MesclarComBug {

    private MesclarComBug() {
    }

    // <region before>
    public static List<Integer> mesclar(List<Integer> a, List<Integer> b) {
        List<Integer> saida = new ArrayList<>();
        int i = 0, j = 0;
        while (i < a.size() && j < b.size()) {
            if (a.get(i) < b.get(j)) {
                saida.add(a.get(i++));
            } else if (a.get(i) > b.get(j)) {
                saida.add(b.get(j++));
            } else {                      // valores iguais: pega um e avança os dois
                saida.add(a.get(i++));
                j++;
            }
        }
        while (i < a.size()) saida.add(a.get(i++));
        while (j < b.size()) saida.add(b.get(j++));
        return saida;
    }
    // </region>
}
