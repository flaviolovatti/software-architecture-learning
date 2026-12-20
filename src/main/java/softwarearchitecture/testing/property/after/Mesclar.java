package softwarearchitecture.testing.property.after;

import java.util.ArrayList;
import java.util.List;

/** A versão corrigida: com valores iguais, pega só o da esquerda e deixa o outro para a próxima volta. */
public final class Mesclar {

    private Mesclar() {
    }

    public static List<Integer> mesclar(List<Integer> a, List<Integer> b) {
        List<Integer> saida = new ArrayList<>();
        int i = 0, j = 0;
        while (i < a.size() && j < b.size()) {
            saida.add(a.get(i) <= b.get(j) ? a.get(i++) : b.get(j++));
        }
        while (i < a.size()) saida.add(a.get(i++));
        while (j < b.size()) saida.add(b.get(j++));
        return saida;
    }
}
