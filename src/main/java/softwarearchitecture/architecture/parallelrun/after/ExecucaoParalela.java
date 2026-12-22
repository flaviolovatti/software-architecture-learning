package softwarearchitecture.architecture.parallelrun.after;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Roda os dois motores sobre o mesmo snapshot imutável e compara vendedor a vendedor.
 * Só o legado é a fonte da verdade: o motor novo calcula, mas nenhum pagamento sai daqui.
 */
public final class ExecucaoParalela {

    private final Motor legado;
    private final Motor novo;

    public ExecucaoParalela(Motor legado, Motor novo) {
        this.legado = legado;
        this.novo = novo;
    }

    public Rodada executar(int numero, List<Venda> vendas) {
        List<Venda> snapshot = List.copyOf(vendas);                 // nenhum dos dois motores enxerga mudanças no meio
        Map<String, Long> pelaLegada = legado.calcular(snapshot);
        Map<String, Long> pelaNova = novo.calcular(snapshot);

        Map<String, Integer> linhas = new java.util.HashMap<>();
        snapshot.forEach(v -> linhas.merge(v.vendedor(), 1, Integer::sum));

        int iguais = 0, toleradas = 0;
        List<Resultado> divergencias = new ArrayList<>();
        for (String vendedor : pelaLegada.keySet()) {
            Resultado r = new Resultado(vendedor, pelaLegada.get(vendedor), pelaNova.get(vendedor));
            if (r.diferenca() == 0) iguais++;
            else if (r.diferenca() <= linhas.get(vendedor)) toleradas++;
            else divergencias.add(r);
        }
        return new Rodada(numero, iguais, toleradas, List.copyOf(divergencias));
    }
}
