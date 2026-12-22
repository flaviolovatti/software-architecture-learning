package softwarearchitecture.connectivity.webhooks.after;

import java.time.Instant;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Os eventos recebidos do banco, guardados antes de qualquer processamento. O lado de quem recebe do outbox. */
public final class Inbox {

    public record Entrada(String idEvento, String corpo, Instant recebidaEm) {
    }

    private final Map<String, Entrada> entradas = new LinkedHashMap<>();
    private final Set<String> processadas = new HashSet<>();

    // <region inbox>
    /** Guarda o evento uma vez só. Num banco de dados: INSERT com o id do evento como chave primária. */
    public boolean guardar(String idEvento, String corpo, Instant agora) {
        return entradas.putIfAbsent(idEvento, new Entrada(idEvento, corpo, agora)) == null;
    }

    public List<Entrada> pendentes() {
        return entradas.values().stream().filter(e -> !processadas.contains(e.idEvento())).toList();
    }

    public void marcarProcessada(String idEvento) {
        processadas.add(idEvento);
    }
    // </region>

    public int tamanho() {
        return entradas.size();
    }
}
