package softwarearchitecture.architecture.parallelrun.after;

import java.util.List;
import java.util.Map;

/** O contrato de cálculo: recebe o mês de vendas e devolve a comissão de cada vendedor, em centavos. */
public interface Motor {

    Map<String, Long> calcular(List<Venda> vendas);
}
