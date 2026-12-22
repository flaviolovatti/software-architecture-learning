package softwarearchitecture.connectivity.reconciliation.before;

import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

/** Antes: um saldo só. Mandou para o banco, debitou, e o saldo já é o final. */
public final class LivroSimples {

    private final Map<String, Long> saldos = new TreeMap<>();
    private final Map<LocalDate, Long> enviadoNoDia = new TreeMap<>();

    public void abrir(String cliente, long centavos) {
        saldos.merge(cliente, centavos, Long::sum);
    }

    // <region before-livro>
    public void registrarEnvio(String referencia, String cliente, long centavos, LocalDate dia) {
        saldos.merge(cliente, -centavos, Long::sum);           // enviou, saiu: não há "a caminho"
        enviadoNoDia.merge(dia, centavos, Long::sum);          // o total do dia, para a conciliação
    }
    // </region>

    public long saldo(String cliente) {
        return saldos.getOrDefault(cliente, 0L);
    }

    public long enviadoNoDia(LocalDate dia) {
        return enviadoNoDia.getOrDefault(dia, 0L);
    }
}
