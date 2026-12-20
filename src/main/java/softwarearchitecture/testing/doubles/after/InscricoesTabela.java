package softwarearchitecture.testing.doubles.after;

import softwarearchitecture.testing.doubles.after.Portas.Inscricoes;

import java.util.ArrayList;
import java.util.List;

/** Faz o papel do banco de verdade: tabela com restrição de unicidade em (aluno, curso). */
public final class InscricoesTabela implements Inscricoes {

    private final List<Inscricao> linhas = new ArrayList<>();

    @Override
    public boolean existe(String aluno, String curso) {
        return linhas.stream().anyMatch(i -> i.aluno().equals(aluno) && i.curso().equals(curso));
    }

    @Override
    public void salvar(Inscricao inscricao) {
        if (existe(inscricao.aluno(), inscricao.curso())) throw new IllegalStateException("violação de unicidade (aluno, curso)");
        linhas.add(inscricao);
    }

    @Override
    public int total() {
        return linhas.size();
    }
}
