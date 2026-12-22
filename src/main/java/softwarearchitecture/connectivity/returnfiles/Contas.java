package softwarearchitecture.connectivity.returnfiles;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Os saldos das lojas na plataforma: o efeito que não pode acontecer duas vezes, nem faltar.
 * O cenário pode programar uma queda do processo no N-ésimo crédito, antes de ele ser gravado.
 */
public final class Contas {

    private final Map<String, Long> saldos = new TreeMap<>();
    private final Map<String, Integer> vezesPorReferencia = new HashMap<>();
    private int quedaEm;

    /** A referência vai para o histórico do lançamento, como o NSU no extrato da loja. */
    public void creditar(String conta, long centavos, String referencia) {
        if (quedaEm > 0 && --quedaEm == 0) {
            throw new QuedaDoProcesso();
        }
        saldos.merge(conta, centavos, Long::sum);
        vezesPorReferencia.merge(referencia, 1, Integer::sum);
    }

    /** Quantas vezes um lançamento com esta referência foi creditado. */
    public int vezes(String referencia) {
        return vezesPorReferencia.getOrDefault(referencia, 0);
    }

    /** O processo cai no N-ésimo crédito a partir de agora, sem gravá-lo. */
    public void programarQuedaNoCredito(int n) {
        this.quedaEm = n;
    }

    public long total() {
        return saldos.values().stream().mapToLong(Long::longValue).sum();
    }
}
