package softwarearchitecture.architecture.modular.after.notificacoes;

import softwarearchitecture.architecture.modular.after.compartilhado.Barramento;
import softwarearchitecture.architecture.modular.after.matricula.api.CursoConcluido;

import java.util.ArrayList;
import java.util.List;

/** Também reage a CursoConcluido, de forma independente dos certificados. */
public final class NotificacoesModulo {

    private final List<String> enviadas = new ArrayList<>();

    public static NotificacoesModulo criar(Barramento barramento) {
        NotificacoesModulo m = new NotificacoesModulo();
        barramento.assinar(CursoConcluido.class, c -> m.enviadas.add("para " + c.aluno() + ": parabéns por concluir " + c.nomeDoCurso()));
        return m;
    }

    public List<String> enviadas() {
        return List.copyOf(enviadas);
    }
}
