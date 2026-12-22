package softwarearchitecture.architecture.slices;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Os arquivos que uma funcionalidade atravessa: a partir da classe de entrada, segue os nomes de classe que aparecem
 * no bytecode (como o verificador do exemplo 04), dentro de uma organização. É o que alguém precisa ler para entender
 * a funcionalidade, e o que uma mudança nesses arquivos pode afetar.
 */
public final class Alcance {

    private final String prefixo;                                      // "softwarearchitecture/architecture/slices/before/"
    private final Pattern nomes;

    public Alcance(String pacote) {
        this.prefixo = pacote.replace('.', '/') + "/";
        this.nomes = Pattern.compile(Pattern.quote(prefixo) + "[A-Za-z0-9_/$]+");
    }

    /** Os arquivos alcançados a partir de {@code entrada}, como caminhos relativos: "service/ReservaService". */
    public Set<String> de(Class<?> entrada) {
        Set<String> arquivos = new TreeSet<>();
        Set<String> vistos = new LinkedHashSet<>();
        Deque<String> fila = new ArrayDeque<>();
        fila.add(entrada.getName().replace('.', '/'));
        while (!fila.isEmpty()) {
            String nome = fila.poll();
            if (!vistos.add(nome)) {
                continue;
            }
            String arquivo = nome.contains("$") ? nome.substring(0, nome.indexOf('$')) : nome;
            arquivos.add(arquivo.substring(prefixo.length()));
            Matcher m = nomes.matcher(bytecode(nome));
            while (m.find()) {
                fila.add(m.group());
            }
        }
        return arquivos;
    }

    /** As classes da organização que chamam {@code metodo} da Reserva: o bytecode menciona os dois nomes. */
    public Set<String> mencionam(Set<String> arquivos, String metodo) {
        Set<String> quem = new TreeSet<>();
        String reserva = Reserva.class.getName().replace('.', '/');
        for (String a : arquivos) {
            String b = bytecode(prefixo + a);
            if (b.contains(reserva) && b.contains(metodo)) {
                quem.add(a);
            }
        }
        return quem;
    }

    /** Métodos escritos à mão no arquivo, sem os que um record gera nem os sintéticos das lambdas. */
    public int metodos(String arquivo) {
        try {
            Class<?> c = Class.forName((prefixo + arquivo).replace('/', '.'));
            Set<String> gerados = new LinkedHashSet<>();
            if (c.isRecord()) {
                Arrays.stream(c.getRecordComponents()).map(RecordComponent::getName).forEach(gerados::add);
                gerados.addAll(Set.of("equals", "hashCode", "toString"));
            }
            return (int) Arrays.stream(c.getDeclaredMethods())
                    .filter(m -> !m.isSynthetic() && !gerados.contains(m.getName()) && !Modifier.isNative(m.getModifiers()))
                    .map(Method::getName).count();
        } catch (ClassNotFoundException e) {
            return 0;
        }
    }

    private static String bytecode(String nome) {
        try (InputStream in = Alcance.class.getClassLoader().getResourceAsStream(nome + ".class")) {
            return in == null ? "" : new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
        } catch (IOException e) {
            return "";
        }
    }
}
