package softwarearchitecture.architecture.evolutionary.after;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Métricas e regras de dependência por release.
 * <p>
 * Instabilidade (Robert Martin): Ca, quantos pacotes dependem dele; Ce, de quantos ele depende;
 * I = Ce / (Ca + Ce). I = 0 é estável (muitos dependem dele); I = 1 é instável.
 * <p>
 * As regras: as dependências permitidas entre camadas, nenhum ciclo, e o domínio sem dependências.
 * Uma dependência fora da lista de permitidas é um atalho de camada.
 */
public final class Metricas {

    /** O que cada pacote pode conhecer. É uma decisão do time, e muda junto com a arquitetura. */
    public static final Map<String, Set<String>> PERMITIDAS = Map.of(
            "web", Set.of("aplicacao"),
            "relatorios", Set.of("aplicacao"),
            "aplicacao", Set.of("dominio"),
            "infra", Set.of("dominio"),
            "dominio", Set.of());

    private Metricas() {
    }

    public static Map<String, Integer> ca(Release r) {
        Map<String, Integer> ca = new HashMap<>();
        r.pacotes().forEach(p -> ca.putIfAbsent(p.nome(), 0));
        for (Pacote p : r.pacotes()) {
            for (String d : p.dependencias()) ca.merge(d, 1, Integer::sum);
        }
        return ca;
    }

    public static Map<String, Double> instabilidade(Release r) {
        Map<String, Integer> ca = ca(r);
        Map<String, Double> out = new HashMap<>();
        for (Pacote p : r.pacotes()) {
            int ce = p.dependencias().size();
            int total = ca.get(p.nome()) + ce;
            out.put(p.nome(), total == 0 ? 0.0 : (double) ce / total);
        }
        return out;
    }

    public static double instabilidadeMedia(Release r) {
        return instabilidade(r).values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    /** Dependências que a lista de permitidas não prevê, como "web → infra". */
    public static List<String> atalhosDeCamada(Release r) {
        List<String> out = new ArrayList<>();
        for (Pacote p : r.pacotes()) {
            Set<String> permitidas = PERMITIDAS.getOrDefault(p.nome(), Set.of());
            new TreeSet<>(p.dependencias()).stream()
                    .filter(d -> !permitidas.contains(d))
                    .forEach(d -> out.add(p.nome() + " → " + d));
        }
        return out;
    }

    /** Grupos de pacotes que dependem uns dos outros em círculo, cada um em ordem alfabética. */
    public static List<Set<String>> ciclos(Release r) {
        Map<String, Set<String>> grafo = new HashMap<>();
        r.pacotes().forEach(p -> grafo.put(p.nome(), p.dependencias()));
        Map<String, Set<String>> alcanca = new HashMap<>();
        grafo.keySet().forEach(n -> alcanca.put(n, alcancaveis(n, grafo)));
        List<Set<String>> out = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        for (String n : new TreeSet<>(grafo.keySet())) {
            if (vistos.contains(n) || !alcanca.get(n).contains(n)) continue;
            Set<String> grupo = new TreeSet<>();
            for (String m : grafo.keySet()) {
                if (alcanca.get(n).contains(m) && alcanca.get(m).contains(n)) grupo.add(m);
            }
            vistos.addAll(grupo);
            out.add(grupo);
        }
        return out;
    }

    /** A regra fixa: nenhum ciclo, e o domínio não depende de nenhum outro pacote. */
    public static List<String> violacoesDaRegraFixa(Release r) {
        List<String> out = new ArrayList<>();
        ciclos(r).forEach(c -> out.add("ciclo entre " + String.join(" ↔ ", c)));
        r.pacotes().stream()
                .filter(p -> p.nome().equals("dominio") && !p.dependencias().isEmpty())
                .forEach(p -> out.add("dominio depende de " + new TreeSet<>(p.dependencias())));
        return out;
    }

    /** A catraca: o número de atalhos de camada não pode crescer em relação à release anterior. */
    public static boolean catracaPassa(Release anterior, Release atual) {
        int antes = anterior == null ? 0 : atalhosDeCamada(anterior).size();
        return atalhosDeCamada(atual).size() <= antes;
    }

    private static Set<String> alcancaveis(String origem, Map<String, Set<String>> grafo) {
        Set<String> out = new HashSet<>();
        Deque<String> fila = new ArrayDeque<>(grafo.getOrDefault(origem, Set.of()));
        while (!fila.isEmpty()) {
            String n = fila.pop();
            if (out.add(n)) fila.addAll(grafo.getOrDefault(n, Set.of()));
        }
        return out;
    }
}
