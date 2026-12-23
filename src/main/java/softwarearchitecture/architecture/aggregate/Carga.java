package softwarearchitecture.architecture.aggregate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * O show e a carga fixa da demo: três setores (100 lugares), cota de meia de 40% e 48 pedidos que chegam
 * de 6 em 6, ao mesmo tempo. Dois cambistas compram em setores diferentes na mesma rodada.
 */
public final class Carga {

    public static final Map<String, Integer> SETORES = new LinkedHashMap<>();

    static {
        SETORES.put("pista", 40);
        SETORES.put("cadeira A", 30);
        SETORES.put("cadeira B", 30);
    }

    public static final int POR_RODADA = 6;

    public static List<Compra> pedidos() {
        List<String> nomes = List.copyOf(SETORES.keySet());
        List<Compra> out = new ArrayList<>();
        for (int n = 1; n <= 48; n++) {
            int qtd = 1 + (n * 5) % 4;
            int meias = n % 2 == 0 || n % 3 == 0 ? qtd : 0;
            String setor = nomes.get(n % 3);
            String cpf = "cpf-" + n;
            if (n >= 3 && n <= 5) {                       // o primeiro cambista: 2 em cada setor, na mesma rodada
                cpf = "cambista-1";
                qtd = 2;
                meias = 0;
            }
            if (n == 20 || n == 21) {                      // o segundo: 3 + 3, em setores diferentes
                cpf = "cambista-2";
                qtd = 3;
                meias = 0;
            }
            out.add(new Compra(n, cpf, setor, qtd, meias));
        }
        return out;
    }

    public static int capacidadeTotal() {
        return SETORES.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** Lei 12.933/2013: a meia-entrada é assegurada em 40% dos ingressos do evento. Acima disso, a produtora pode recusar. */
    public static int cotaDeMeia() {
        return capacidadeTotal() * 40 / 100;
    }

    private Carga() {
    }
}
