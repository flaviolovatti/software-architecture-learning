package softwarearchitecture.testing.doubles.after;

import softwarearchitecture.testing.doubles.after.Portas.Inscricoes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

// <region contract>
/**
 * O mesmo conjunto de verificações roda contra o fake e contra a implementação "real".
 * É o que garante que o fake não mente: se os dois divergem, o contrato diz onde.
 */
public final class ContratoDeInscricoes {

    private ContratoDeInscricoes() {
    }

    public static List<String> falhas(Supplier<Inscricoes> fabrica) {
        List<String> falhas = new ArrayList<>();
        LocalDateTime t = LocalDateTime.parse("2026-03-10T09:00");

        Inscricoes a = fabrica.get();
        a.salvar(new Inscricao("Ana", "java", t));
        if (!a.existe("Ana", "java")) falhas.add("depois de salvar, existe() deve ser verdadeiro");
        if (a.existe("Ana", "sql")) falhas.add("existe() não deve confundir cursos");

        Inscricoes b = fabrica.get();
        b.salvar(new Inscricao("Ana", "java", t));
        try {
            b.salvar(new Inscricao("Ana", "java", t));
            falhas.add("salvar() deve recusar a inscrição duplicada");
        } catch (IllegalStateException esperado) {
            // comportamento certo
        }
        if (b.total() != 1) falhas.add("depois de recusar a duplicada, total() deve continuar 1 (está " + b.total() + ")");
        return falhas;
    }
}
// </region>
