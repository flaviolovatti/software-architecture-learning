package softwarearchitecture.architecture.eventstorming.after;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * O mapa de um event storming: eventos, comandos, agregados, políticas e sistemas externos, e as setas entre eles.
 * O mapa é o que a sala produziu: a análise aponta o que está faltando e sugere onde as fronteiras caem.
 */
public final class Mapa {

    public enum Tipo { EVENTO, COMANDO, AGREGADO, POLITICA, EXTERNO }

    public record Post(Tipo tipo, String nome) {
    }

    public record Politica(String nome, boolean sincrona) {
    }

    public record Achado(String tipo, String detalhe) {
    }

    private final Map<String, Post> posts = new HashMap<>();
    private final Map<String, String> emitidoPor = new HashMap<>();   // evento → agregado/externo que o emite
    private final Map<String, String> disparaPolitica = new HashMap<>();   // evento → política
    private final Map<String, Politica> politicas = new HashMap<>();
    private final Map<String, String> politicaChama = new HashMap<>();   // política → comando
    private final Map<String, Set<String>> comandoTratadoPor = new HashMap<>();   // comando → agregados

    public void adicionar(Tipo tipo, String nome) {
        posts.put(nome, new Post(tipo, nome));
    }

    public void emite(String produtor, String evento) {
        emitidoPor.put(evento, produtor);
    }

    public void dispara(String evento, String politica) {
        disparaPolitica.put(evento, politica);
    }

    public void politica(String nome, boolean sincrona) {
        adicionar(Tipo.POLITICA, nome);
        politicas.put(nome, new Politica(nome, sincrona));
    }

    public void chama(String politica, String comando) {
        politicaChama.put(politica, comando);
    }

    public void tratadoPor(String comando, String agregado) {
        comandoTratadoPor.computeIfAbsent(comando, k -> new LinkedHashSet<>()).add(agregado);
    }

    /** Eventos sem produtor, comandos sem dono ou com dono ambíguo: os pontos quentes da sessão. */
    public List<Achado> pontosQuentes() {
        List<Achado> out = new ArrayList<>();
        for (Post p : posts.values()) {
            if (p.tipo() == Tipo.EVENTO && !emitidoPor.containsKey(p.nome())) {
                out.add(new Achado("evento órfão", p.nome() + " não tem agregado ou sistema que o emita"));
            }
            if (p.tipo() == Tipo.COMANDO) {
                Set<String> donos = comandoTratadoPor.getOrDefault(p.nome(), Set.of());
                if (donos.isEmpty()) out.add(new Achado("comando sem dono", p.nome() + " não é tratado por nenhum agregado"));
                if (donos.size() > 1) out.add(new Achado("dono ambíguo", p.nome() + " é tratado por " + donos));
            }
        }
        return out;
    }

    /**
     * Sugere contextos: agregados ligados por uma política síncrona ficam no mesmo contexto, porque a conversa é
     * na mesma transação. Ligados por evento, vão para contextos diferentes.
     */
    public List<Set<String>> contextosSugeridos() {
        Map<String, String> pai = new HashMap<>();
        for (Post p : posts.values()) if (p.tipo() == Tipo.AGREGADO) pai.put(p.nome(), p.nome());
        for (Politica pol : politicas.values()) {
            if (!pol.sincrona()) continue;
            String evento = disparaPolitica.entrySet().stream().filter(e -> e.getValue().equals(pol.nome())).map(Map.Entry::getKey).findFirst().orElse(null);
            String produtor = evento == null ? null : emitidoPor.get(evento);
            String comando = politicaChama.get(pol.nome());
            String consumidor = comando == null ? null : comandoTratadoPor.getOrDefault(comando, Set.of()).stream().findFirst().orElse(null);
            if (produtor != null && consumidor != null && pai.containsKey(produtor) && pai.containsKey(consumidor)) {
                pai.put(find(pai, produtor), find(pai, consumidor));
            }
        }
        Map<String, Set<String>> grupos = new HashMap<>();
        for (String agregado : pai.keySet()) grupos.computeIfAbsent(find(pai, agregado), k -> new LinkedHashSet<>()).add(agregado);
        return new ArrayList<>(grupos.values());
    }

    private static String find(Map<String, String> pai, String x) {
        while (!pai.get(x).equals(x)) x = pai.get(x);
        return x;
    }
}
