package softwarearchitecture.testing.characterization.after;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Grava o que o código faz hoje, entrada por entrada, como texto. O golden master não sabe o que é certo:
 * só registra o que existe, e qualquer mudança aparece como diferença.
 */
public final class GoldenMaster {

    private GoldenMaster() {
    }

    /** A grade de entradas que cobre o domínio: pesos de 0,5 a 31 kg, todas as UFs e cupons de teste. */
    public static List<Entrada> grade() {
        List<Entrada> out = new ArrayList<>();
        String[] ufs = {"SP", "RJ", "MG", "PR", "BA"};
        String[] cupons = {null, "FRETE10", "frete10", " Frete10 ", "OUTRO"};
        for (double peso = 0.5; peso <= 31.0; peso += 0.25) {
            for (String uf : ufs) {
                for (String cupom : cupons) out.add(new Entrada(peso, uf, cupom));
            }
        }
        return out;
    }

    public static List<String> gravar(Function<Entrada, String> sistema, List<Entrada> entradas) {
        return entradas.stream().map(e -> e + " -> " + sistema.apply(e)).toList();
    }

    /** As linhas que diferem entre o golden e o sistema atual. */
    public static List<String> diferencas(List<String> golden, List<String> atual) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < golden.size(); i++) {
            if (!golden.get(i).equals(atual.get(i))) out.add(golden.get(i) + "   ≠   " + atual.get(i));
        }
        return out;
    }
}
