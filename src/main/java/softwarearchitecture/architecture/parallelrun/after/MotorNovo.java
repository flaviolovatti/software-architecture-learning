package softwarearchitecture.architecture.parallelrun.after;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * O motor novo: 5% sobre o líquido do vendedor, arredondado uma vez no total.
 * A versão de partida ignora os estornos (consideraEstornos = false). Foi o defeito que a rodada paralela encontrou.
 */
public final class MotorNovo implements Motor {

    private final boolean consideraEstornos;

    public MotorNovo(boolean consideraEstornos) {
        this.consideraEstornos = consideraEstornos;
    }

    @Override
    public Map<String, Long> calcular(List<Venda> vendas) {
        Map<String, Long> liquido = new TreeMap<>();
        Map<String, Long> out = new TreeMap<>();
        for (Venda v : vendas) {
            out.putIfAbsent(v.vendedor(), 0L);
            if (v.estorno() && !consideraEstornos) continue;   // o defeito: estornos somem da conta
            liquido.merge(v.vendedor(), v.estorno() ? -v.centavos() : v.centavos(), Long::sum);
        }
        liquido.forEach((vendedor, valor) -> out.put(vendedor, Math.round(valor * 0.05)));
        return out;
    }
}
