package softwarearchitecture.architecture.modular.before.matricula;

import softwarearchitecture.architecture.modular.before.catalogo.Curso;
import softwarearchitecture.architecture.modular.before.catalogo.CursoRepo;
import softwarearchitecture.architecture.modular.before.certificados.CertificadoGerador;

import java.util.HashSet;
import java.util.Set;

public class MatriculaServico {

    private final CursoRepo cursos;                 // entranhas do catálogo
    private final CertificadoGerador certificados;  // entranhas dos certificados
    public final Set<String> concluidos = new HashSet<>();

    public MatriculaServico(CursoRepo cursos, CertificadoGerador certificados) {
        this.cursos = cursos;
        this.certificados = certificados;
    }

    // <region before>
    /** Cada módulo chama as classes de dentro dos outros; e os outros chamam esta de volta. */
    public void concluir(String aluno, String cursoId) {
        Curso curso = cursos.porId(cursoId);                          // lê o repositório do catálogo direto
        concluidos.add(aluno + ":" + cursoId);
        certificados.emitir(aluno, curso.nome(), curso.horas());      // chama o gerador, que chama esta classe de volta
    }
    // </region>
}
