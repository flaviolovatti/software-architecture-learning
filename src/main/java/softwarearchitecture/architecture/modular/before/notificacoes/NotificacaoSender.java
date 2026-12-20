package softwarearchitecture.architecture.modular.before.notificacoes;

import softwarearchitecture.architecture.modular.before.matricula.MatriculaServico;

import java.util.ArrayList;
import java.util.List;

public class NotificacaoSender {

    private MatriculaServico matriculas;                 // só para saber se o aluno ainda está ativo
    public final List<String> enviadas = new ArrayList<>();

    public void ligar(MatriculaServico matriculas) {
        this.matriculas = matriculas;
    }

    public void enviar(String aluno, String texto) {
        enviadas.add("para " + aluno + ": " + texto);
    }
}
