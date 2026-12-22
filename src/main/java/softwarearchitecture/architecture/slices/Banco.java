package softwarearchitecture.architecture.slices;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A tabela de reservas, em memória. As duas organizações gravam no mesmo lugar, do mesmo jeito. */
public final class Banco {

    private final Map<Long, Reserva> linhas = new LinkedHashMap<>();
    private long proximo = 1;

    public long novoId() {
        return proximo++;
    }

    public void gravar(Reserva r) {
        linhas.put(r.id(), r);
    }

    public Reserva ler(long id) {
        return linhas.get(id);
    }

    public List<Reserva> todas() {
        return new ArrayList<>(linhas.values());
    }
}
