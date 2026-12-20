package softwarearchitecture.architecture.modular;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// <region rule>
/**
 * Verificador de fronteiras entre módulos. Lê os nomes de classe que aparecem no bytecode de cada classe
 * (campos, parâmetros e também o corpo dos métodos) e aplica duas regras:
 * 1. um módulo só pode mencionar tipos de outro módulo se eles estiverem no subpacote api;
 * 2. o grafo de dependências entre módulos não pode ter ciclo.
 */
public final class VerificadorDeModulos {

    private final String prefixo;                                        // ex.: "softwarearchitecture.architecture.modular.after."
    private final Pattern nomes;
    private final Map<String, Set<String>> grafo = new LinkedHashMap<>();
    private final Set<String> violacoes = new LinkedHashSet<>();

    public VerificadorDeModulos(String prefixo) {
        this.prefixo = prefixo;
        this.nomes = Pattern.compile(Pattern.quote(prefixo.replace('.', '/')) + "[A-Za-z0-9_/$]+");
    }

    public VerificadorDeModulos examinar(Class<?>... classes) {
        for (Class<?> c : classes) {
            String de = modulo(c.getPackageName());
            if (de == null) continue;
            grafo.computeIfAbsent(de, k -> new LinkedHashSet<>());
            for (String usado : nomesNoBytecode(c)) {                    // "pacote.Classe"
                String pacote = usado.substring(0, usado.lastIndexOf('.'));
                String para = modulo(pacote);
                if (para == null || para.equals(de) || para.equals("compartilhado")) continue;
                grafo.get(de).add(para);
                if (!pacote.endsWith(".api"))
                    violacoes.add(de + " → " + para + ": " + c.getSimpleName() + " usa " + usado.substring(usado.lastIndexOf('.') + 1) + " (fora de api)");
            }
        }
        return this;
    }

    public List<String> violacoes() {
        return List.copyOf(violacoes);
    }

    /** Devolve um ciclo como "a → b → a", ou null se o grafo for acíclico. */
    public String ciclo() {
        for (String inicio : grafo.keySet()) {
            String achado = buscar(inicio, inicio, new ArrayList<>(List.of(inicio)), new LinkedHashSet<>());
            if (achado != null) return achado;
        }
        return null;
    }

    public Map<String, Set<String>> dependencias() {
        return grafo;
    }

    private String buscar(String alvo, String atual, List<String> caminho, Set<String> vistos) {
        for (String prox : grafo.getOrDefault(atual, Set.of())) {
            if (prox.equals(alvo)) return String.join(" → ", caminho) + " → " + alvo;
            if (vistos.add(prox)) {
                caminho.add(prox);
                String r = buscar(alvo, prox, caminho, vistos);
                if (r != null) return r;
                caminho.remove(caminho.size() - 1);
            }
        }
        return null;
    }

    private String modulo(String pacote) {
        if (!(pacote + ".").startsWith(prefixo)) return null;
        String resto = pacote.length() < prefixo.length() ? "" : pacote.substring(prefixo.length());
        int ponto = resto.indexOf('.');
        return resto.isEmpty() ? null : ponto < 0 ? resto : resto.substring(0, ponto);
    }

    /** Os nomes de classe ficam como texto no arquivo .class; um regex basta para listá-los. */
    private Set<String> nomesNoBytecode(Class<?> c) {
        String recurso = c.getName().substring(c.getPackageName().length() + 1) + ".class";
        try (InputStream in = c.getResourceAsStream(recurso)) {
            String bytes = new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
            Set<String> achados = new LinkedHashSet<>();
            Matcher m = nomes.matcher(bytes);
            while (m.find()) achados.add(m.group().replace('/', '.').replaceAll("\\$.*", ""));
            achados.remove(c.getName());
            return achados;
        } catch (IOException e) {
            throw new IllegalStateException("não consegui ler o bytecode de " + c, e);
        }
    }
}
// </region>
