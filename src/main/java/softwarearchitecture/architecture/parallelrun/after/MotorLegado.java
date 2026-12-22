package softwarearchitecture.architecture.parallelrun.after;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** O legado: 5% linha a linha, truncado em cada linha. */
public final class MotorLegado implements Motor {

    @Override
    public Map<String, Long> calcular(List<Venda> vendas) {
        Map<String, Long> out = new TreeMap<>();
        for (Venda v : vendas) {
            long comissao = v.centavos() * 5 / 100;
            out.merge(v.vendedor(), v.estorno() ? -comissao : comissao, Long::sum);
        }
        return out;
    }
}
