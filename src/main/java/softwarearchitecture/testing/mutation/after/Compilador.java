package softwarearchitecture.testing.mutation.after;

import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.List;

/** Compila um texto-fonte em memória e carrega a classe resultante, sem escrever nada em disco. */
public final class Compilador {

    private Compilador() {
    }

    private static final String CLASSE = "softwarearchitecture.testing.mutation.after.Frete";

    /** Devolve o método {@code calcular} da versão compilada, ou null se o código não compila. */
    public static Method compilar(String fonte) {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        JavaFileObject entrada = new SimpleJavaFileObject(URI.create("string:///" + CLASSE.replace('.', '/') + ".java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignore) {
                return fonte;
            }
        };
        var gerenciador = new javax.tools.ForwardingJavaFileManager<>(javac.getStandardFileManager(null, null, null)) {
            @Override
            public JavaFileObject getJavaFileForOutput(Location l, String nome, JavaFileObject.Kind k, javax.tools.FileObject s) {
                return new SimpleJavaFileObject(URI.create("mem:///" + nome), k) {
                    @Override
                    public OutputStream openOutputStream() {
                        return bytes;
                    }
                };
            }
        };
        boolean ok = javac.getTask(null, gerenciador, d -> { }, List.of("-proc:none"), null, List.of(entrada)).call();
        if (!ok) return null;
        try {
            ClassLoader cl = new ClassLoader(null) {
                @Override
                protected Class<?> findClass(String n) throws ClassNotFoundException {
                    if (!n.equals(CLASSE)) throw new ClassNotFoundException(n);
                    byte[] b = bytes.toByteArray();
                    return defineClass(n, b, 0, b.length);
                }
            };
            return cl.loadClass(CLASSE).getMethod("calcular", int.class, boolean.class);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
