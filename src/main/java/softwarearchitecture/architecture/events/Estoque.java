package softwarearchitecture.architecture.events;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * O estoque: reserva uma unidade por pedido e devolve quando mandam liberar. As duas operações podem ser repetidas, e
 * uma reserva que chega depois da liberação é recusada, para que um comando atrasado não prenda a unidade de novo.
 */
public final class Estoque {

    private final int[] saldo;
    private final Map<Long, Integer> reservas = new HashMap<>();
    private final Set<Long> liberados = new HashSet<>();

    public Estoque(int produtos, int unidades) {
        saldo = new int[produtos];
        java.util.Arrays.fill(saldo, unidades);
    }

    /** Devolve {@code null} se reservou, ou o motivo da recusa. */
    public String reservar(Pedido p) {
        if (reservas.containsKey(p.id())) {
            return null;
        }
        if (liberados.contains(p.id())) {
            return "pedido já cancelado";
        }
        if (saldo[p.produto()] == 0) {
            return "esgotado";
        }
        saldo[p.produto()]--;
        reservas.put(p.id(), p.produto());
        return null;
    }

    public void liberar(long pedido) {
        liberados.add(pedido);
        Integer produto = reservas.remove(pedido);
        if (produto != null) {
            saldo[produto]++;
        }
    }

    public boolean reservado(long pedido) {
        return reservas.containsKey(pedido);
    }
}
