package softwarearchitecture.architecture.branchbyabstraction.after;

import java.util.HashMap;
import java.util.Map;

/** Uma flag por chamador: a porcentagem de pedidos que vai para o motor novo. Mudar é uma linha. */
public final class Flags {

    private final Map<String, Integer> percentuais = new HashMap<>();

    public void ligar(String chamador, int percentual) {
        percentuais.put(chamador, percentual);
    }

    public int de(String chamador) {
        return percentuais.getOrDefault(chamador, 0);
    }
}
