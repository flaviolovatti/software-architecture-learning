package softwarearchitecture.testing.doubles.after;

import softwarearchitecture.testing.doubles.after.Portas.Auditoria;
import softwarearchitecture.testing.doubles.after.Portas.Inscricoes;
import softwarearchitecture.testing.doubles.after.Portas.Mensageiro;
import softwarearchitecture.testing.doubles.after.Portas.Relogio;

/** Caso de uso, versão 1: confere, grava, avisa e audita. */
public class ConfirmarInscricao {

    protected final Inscricoes inscricoes;
    protected final Mensageiro mensageiro;
    protected final Relogio relogio;
    protected final Auditoria auditoria;

    public ConfirmarInscricao(Inscricoes inscricoes, Mensageiro mensageiro, Relogio relogio, Auditoria auditoria) {
        this.inscricoes = inscricoes;
        this.mensageiro = mensageiro;
        this.relogio = relogio;
        this.auditoria = auditoria;
    }

    /** Só consulta: não envia nada, não audita, não lê o relógio. */
    public boolean jaInscrito(String aluno, String curso) {
        return inscricoes.existe(aluno, curso);
    }

    public Inscricao executar(String aluno, String curso) {
        if (inscricoes.existe(aluno, curso)) throw new IllegalStateException("já inscrito");
        Inscricao inscricao = new Inscricao(aluno, curso, relogio.agora());
        inscricoes.salvar(inscricao);
        mensageiro.enviar(aluno, "Inscrição confirmada em " + curso);
        auditoria.registrar("inscricao " + aluno + " " + curso);
        return inscricao;
    }
}
