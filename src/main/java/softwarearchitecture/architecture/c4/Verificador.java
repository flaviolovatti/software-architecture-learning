package softwarearchitecture.architecture.c4;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Confere o modelo contra o código, por reflexão: quais contêineres o código de cada pacote realmente referencia.
 * Relação EVENTO com dependência direta é violação. Relação SINCRONA sem dependência é modelo desatualizado.
 * Referência de tipo, campo, parâmetro e retorno contam como dependência.
 */
public final class Verificador {

    private Verificador() {
    }

    /** Os pacotes-contêiner que as classes de um contêiner referenciam, lidos do código real. */
    public static Set<String> referenciados(Class<?> classe, String pacoteDoConteiner, List<String> pacotesConhecidos) {
        Set<String> out = new TreeSet<>();
        List<Class<?>> tipos = new ArrayList<>();
        for (Field f : classe.getDeclaredFields()) tipos.add(f.getType());
        for (Constructor<?> c : classe.getDeclaredConstructors()) tipos.addAll(List.of(c.getParameterTypes()));
        for (Method m : classe.getDeclaredMethods()) {
            tipos.addAll(List.of(m.getParameterTypes()));
            tipos.add(m.getReturnType());
        }
        for (Class<?> t : tipos) {
            for (String p : pacotesConhecidos) {
                if (!p.equals(pacoteDoConteiner) && t.getName().contains("." + p + ".")) out.add(p);
            }
        }
        return out;
    }

    public static List<String> verificar(Modelo.Relacao r, Set<String> dependenciasReais) {
        List<String> problemas = new ArrayList<>();
        String pacoteDestino = Modelo.CONTEINERS.stream().filter(c -> c.nome().equals(r.destino())).findFirst().orElseThrow().pacote();
        boolean dependeDoDestino = dependenciasReais.contains(pacoteDestino);
        if (r.tipo() == Modelo.Tipo.EVENTO && dependeDoDestino) {
            problemas.add(r.origem() + " → " + r.destino() + ": modelo diz EVENTO, mas o código conhece o destino");
        }
        if (r.tipo() == Modelo.Tipo.SINCRONA && !dependeDoDestino) {
            problemas.add(r.origem() + " → " + r.destino() + ": modelo diz SÍNCRONA, mas o código não chama o destino");
        }
        return problemas;
    }
}
