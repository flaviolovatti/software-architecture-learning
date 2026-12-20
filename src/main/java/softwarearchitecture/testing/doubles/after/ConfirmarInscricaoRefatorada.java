package softwarearchitecture.testing.doubles.after;

import softwarearchitecture.testing.doubles.after.Portas.Auditoria;
import softwarearchitecture.testing.doubles.after.Portas.Inscricoes;
import softwarearchitecture.testing.doubles.after.Portas.Mensageiro;
import softwarearchitecture.testing.doubles.after.Portas.Relogio;

/**
 * Versão 2, depois de uma refatoração: o comportamento que o usuário vê é o mesmo, mas por dentro
 * a ordem das chamadas mudou e a conferência prévia (existe) saiu, porque salvar já recusa duplicadas.
 */
public class ConfirmarInscricaoRefatorada extends ConfirmarInscricao {

    public ConfirmarInscricaoRefatorada(Inscricoes inscricoes, Mensageiro mensageiro, Relogio relogio, Auditoria auditoria) {
        super(inscricoes, mensageiro, relogio, auditoria);
    }

    @Override
    public Inscricao executar(String aluno, String curso) {
        Inscricao inscricao = new Inscricao(aluno, curso, relogio.agora());
        inscricoes.salvar(inscricao);                                       // recusa duplicada por conta própria
        auditoria.registrar("inscricao " + aluno + " " + curso);            // auditoria agora vem antes do aviso
        mensageiro.enviar(aluno, "Inscrição confirmada em " + curso);
        return inscricao;
    }
}
