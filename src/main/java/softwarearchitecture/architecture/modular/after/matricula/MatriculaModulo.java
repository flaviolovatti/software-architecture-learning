package softwarearchitecture.architecture.modular.after.matricula;

import softwarearchitecture.architecture.modular.after.catalogo.api.CatalogoApi;
import softwarearchitecture.architecture.modular.after.compartilhado.Barramento;
import softwarearchitecture.architecture.modular.after.matricula.api.CursoConcluido;
import softwarearchitecture.architecture.modular.after.matricula.api.MatriculaApi;

import java.util.HashSet;
import java.util.Set;

// <region module>
/** Monta o módulo: recebe só APIs de outros módulos e o barramento. A implementação não sai daqui. */
public final class MatriculaModulo {

    private MatriculaModulo() {
    }

    public static MatriculaApi criar(CatalogoApi catalogo, Barramento barramento) {
        return new MatriculaImpl(catalogo, barramento);
    }
}

final class MatriculaImpl implements MatriculaApi {
    private final CatalogoApi catalogo;
    private final Barramento barramento;
    private final Set<String> ativas = new HashSet<>();

    MatriculaImpl(CatalogoApi catalogo, Barramento barramento) {
        this.catalogo = catalogo;
        this.barramento = barramento;
    }

    @Override
    public void matricular(String aluno, String cursoId) {
        catalogo.curso(cursoId).orElseThrow(() -> new IllegalArgumentException("curso inexistente: " + cursoId));
        ativas.add(aluno + ":" + cursoId);
    }

    @Override
    public void concluir(String aluno, String cursoId) {
        if (!ativas.remove(aluno + ":" + cursoId)) throw new IllegalStateException(aluno + " não está matriculado em " + cursoId);
        var curso = catalogo.curso(cursoId).orElseThrow();
        barramento.publicar(new CursoConcluido(aluno, cursoId, curso.nome(), curso.horas()));
    }
}
// </region>
