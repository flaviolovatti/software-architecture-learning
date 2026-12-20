package softwarearchitecture.architecture.modular.after.matricula.api;

/** Fato publicado pelo módulo Matrícula. Quem se interessar assina, e a Matrícula não sabe quem são. */
public record CursoConcluido(String aluno, String cursoId, String nomeDoCurso, int horas) {
}
