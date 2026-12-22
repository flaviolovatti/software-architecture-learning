package softwarearchitecture.connectivity.webhooks;

import java.util.Map;
import java.util.TreeMap;

/** Os saldos das lojas na plataforma: o efeito que não pode acontecer duas vezes. */
public final class Contas {

    private final Map<String, Long> saldos = new TreeMap<>();

    public void creditar(String conta, long centavos) {
        saldos.merge(conta, centavos, Long::sum);
    }

    public long saldo(String conta) {
        return saldos.getOrDefault(conta, 0L);
    }
}
