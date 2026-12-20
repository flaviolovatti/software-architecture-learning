package softwarearchitecture.testing.doubles.after;

import softwarearchitecture.common.Console;

/** Um minúsculo executor de testes: roda, imprime ✓ ou ✗ e devolve se passou. Sem dependências. */
public final class MiniTeste {

    private MiniTeste() {
    }

    public static boolean rodar(String nome, Runnable teste) {
        try {
            teste.run();
            Console.say("✓ %s", nome);
            return true;
        } catch (AssertionError | RuntimeException e) {
            Console.say("✗ %s → %s", nome, e.getMessage());
            return false;
        }
    }

    public static void afirmar(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
    }
}
