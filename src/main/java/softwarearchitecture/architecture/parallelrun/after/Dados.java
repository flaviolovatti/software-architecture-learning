package softwarearchitecture.architecture.parallelrun.after;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** O mês de vendas: 300 vendedores, uma semente por rodada. A mesma semente sempre gera o mesmo mês. */
public final class Dados {

    private Dados() {
    }

    public static List<Venda> mes(long semente) {
        Random r = new Random(semente);
        List<Venda> out = new ArrayList<>();
        for (int i = 1; i <= 300; i++) {
            String vendedor = String.format("v%03d", i);
            int linhas = 1 + r.nextInt(6);
            for (int j = 0; j < linhas; j++) {
                long valor = 5_000 + r.nextInt(195_001);              // de R$ 50,00 a R$ 2.000,00
                boolean estorno = j > 0 && r.nextInt(10) == 0;        // cerca de 1 em cada 10 linhas, depois da primeira
                out.add(new Venda(vendedor, valor, estorno));
            }
        }
        return out;
    }
}
