package softwarearchitecture.architecture.events;

import java.util.HashSet;
import java.util.Set;

/**
 * O pagamento: cobra uma vez por pedido e estorna quando mandam. Um estorno que chega antes da cobrança fica anotado,
 * e a cobrança atrasada que vier depois é recusada.
 */
public final class Pagamento {

    private final Set<Long> cobrados = new HashSet<>();
    private final Set<Long> estornados = new HashSet<>();
    private final Set<Long> devolvidos = new HashSet<>();

    /** Devolve {@code null} se cobrou, ou o motivo da recusa. */
    public String cobrar(Pedido p) {
        if (estornados.contains(p.id())) {
            return "pedido já cancelado";
        }
        if (cobrados.contains(p.id())) {
            return null;
        }
        if (p.cartaoRecusado()) {
            return "cartão recusado";
        }
        cobrados.add(p.id());
        return null;
    }

    public void estornar(long pedido) {
        if (estornados.add(pedido) && cobrados.contains(pedido)) {
            devolvidos.add(pedido);
        }
    }

    /** O cliente está pagando por este pedido: cobrado e não estornado. */
    public boolean cobrado(long pedido) {
        return cobrados.contains(pedido) && !estornados.contains(pedido);
    }

    /** O cliente viu a cobrança e depois o estorno. */
    public boolean devolvido(long pedido) {
        return devolvidos.contains(pedido);
    }

    public int estornos() {
        return devolvidos.size();
    }
}
