package softwarearchitecture.architecture.branchbyabstraction;

import java.util.Map;

/** Tabela de preços unitários. É compartilhada: o que muda entre os motores é a regra de cálculo, não o catálogo. */
public final class Precos {

    private static final Map<String, Long> UNITARIOS = Map.of("A", 1999L, "B", 2450L, "C", 333L);

    private Precos() {
    }

    public static long unitario(String sku) {
        return UNITARIOS.get(sku);
    }
}
