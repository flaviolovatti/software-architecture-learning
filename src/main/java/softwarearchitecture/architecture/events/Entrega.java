package softwarearchitecture.architecture.events;

import java.util.HashSet;
import java.util.Set;

/** A entrega: despacha uma vez por pedido. Despachado não tem volta: não existe "desdespachar". */
public final class Entrega {

    private final Set<Long> despachados = new HashSet<>();

    /** Devolve {@code null} se despachou, ou o motivo da recusa. */
    public String despachar(Pedido p) {
        if (despachados.contains(p.id())) {
            return null;
        }
        if (p.semCobertura()) {
            return "CEP sem cobertura";
        }
        despachados.add(p.id());
        return null;
    }

    public boolean despachado(long pedido) {
        return despachados.contains(pedido);
    }
}
