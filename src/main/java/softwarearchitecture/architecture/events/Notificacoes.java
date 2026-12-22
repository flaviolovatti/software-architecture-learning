package softwarearchitecture.architecture.events;

import java.util.HashMap;
import java.util.Map;

/** Avisa o cliente do resultado do pedido. Guarda quando cada cliente soube, e o que soube. */
public final class Notificacoes {

    private final Map<Long, Long> quando = new HashMap<>();
    private final Map<Long, String> resultado = new HashMap<>();

    public void avisar(long pedido, long agora, String texto) {
        quando.putIfAbsent(pedido, agora);
        resultado.putIfAbsent(pedido, texto);
    }

    public Long quando(long pedido) {
        return quando.get(pedido);
    }

    public String resultado(long pedido) {
        return resultado.get(pedido);
    }
}
