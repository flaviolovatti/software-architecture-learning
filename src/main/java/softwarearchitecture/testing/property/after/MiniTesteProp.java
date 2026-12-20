package softwarearchitecture.testing.property.after;

import softwarearchitecture.common.Console;

import java.util.List;

/** Confere um exemplo e imprime ✓ ou ✗. */
public final class MiniTesteProp {

    private MiniTesteProp() {
    }

    public static void exemplo(String nome, List<Integer> obtido, List<Integer> esperado) {
        if (obtido.equals(esperado)) Console.say("✓ %s = %s", nome, obtido);
        else Console.say("✗ %s: esperava %s e veio %s", nome, esperado, obtido);
    }
}
