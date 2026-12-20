package softwarearchitecture.architecture.modular.after.matricula.api;

// <region api>
/** A porta do módulo Matrícula. */
public interface MatriculaApi {
    void matricular(String aluno, String cursoId);

    /** Conclui o curso e publica {@link CursoConcluido}. */
    void concluir(String aluno, String cursoId);
}
// </region>
