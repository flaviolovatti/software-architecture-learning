package softwarearchitecture.testing.approval.after;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Compara o texto gerado com um arquivo aprovado por uma pessoa. Sem arquivo aprovado, o teste fica pendente.
 * Se o texto mudou, o recebido vai ao lado do aprovado para o diff, e a pessoa decide se é intencional.
 */
public final class Aprovacao {

    public enum Resultado { APROVADO, PENDENTE, DIFERENTE }

    private final Path pasta;

    public Aprovacao(Path pasta) {
        this.pasta = pasta;
    }

    public Resultado verificar(String nome, String recebido) throws IOException {
        Path aprovado = pasta.resolve(nome + ".approved.txt");
        Path recebidoArquivo = pasta.resolve(nome + ".received.txt");
        if (!Files.exists(aprovado)) {
            Files.writeString(recebidoArquivo, recebido);
            return Resultado.PENDENTE;
        }
        if (Files.readString(aprovado).equals(recebido)) {
            Files.deleteIfExists(recebidoArquivo);
            return Resultado.APROVADO;
        }
        Files.writeString(recebidoArquivo, recebido);
        return Resultado.DIFERENTE;
    }

    /** O que a pessoa faz depois de revisar: o recebido vira o aprovado. */
    public void aprovar(String nome) throws IOException {
        Files.move(pasta.resolve(nome + ".received.txt"), pasta.resolve(nome + ".approved.txt"),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    /** As linhas diferentes entre o aprovado e o recebido, para a revisão. */
    public List<String> diff(String nome) throws IOException {
        List<String> a = Files.readAllLines(pasta.resolve(nome + ".approved.txt"));
        List<String> r = Files.readAllLines(pasta.resolve(nome + ".received.txt"));
        List<String> out = new ArrayList<>();
        for (int i = 0; i < Math.max(a.size(), r.size()); i++) {
            String x = i < a.size() ? a.get(i) : "";
            String y = i < r.size() ? r.get(i) : "";
            if (!x.equals(y)) out.add("linha " + (i + 1) + ": '" + x + "' → '" + y + "'");
        }
        return out;
    }
}
