package softwarearchitecture.testing.doubles.after;

import softwarearchitecture.testing.doubles.after.Portas.Auditoria;
import softwarearchitecture.testing.doubles.after.Portas.Inscricoes;
import softwarearchitecture.testing.doubles.after.Portas.Mensageiro;
import softwarearchitecture.testing.doubles.after.Portas.Relogio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// <region doubles>
/** Os cinco tipos de dublê, cada um com um papel diferente no teste. */
public final class Dubles {

    private Dubles() {
    }

    /** DUMMY: preenche um parâmetro que o teste não usa. Se alguém chamar, o teste quebra de propósito. */
    public static final class AuditoriaDummy implements Auditoria {
        @Override
        public void registrar(String evento) {
            throw new AssertionError("este teste não deveria auditar nada");
        }
    }

    /** STUB: devolve respostas prontas. Aqui, um relógio parado. */
    public static final class RelogioStub implements Relogio {
        private final LocalDateTime fixo;

        public RelogioStub(LocalDateTime fixo) {
            this.fixo = fixo;
        }

        @Override
        public LocalDateTime agora() {
            return fixo;
        }
    }

    /** FAKE: uma implementação que funciona de verdade, só que mais simples (em memória, sem banco). */
    public static final class InscricoesFake implements Inscricoes {
        private final List<Inscricao> guardadas = new ArrayList<>();
        private final boolean recusaDuplicada;

        public InscricoesFake(boolean recusaDuplicada) {
            this.recusaDuplicada = recusaDuplicada;
        }

        @Override
        public boolean existe(String aluno, String curso) {
            return guardadas.stream().anyMatch(i -> i.aluno().equals(aluno) && i.curso().equals(curso));
        }

        @Override
        public void salvar(Inscricao inscricao) {
            if (recusaDuplicada && existe(inscricao.aluno(), inscricao.curso())) throw new IllegalStateException("duplicada");
            guardadas.add(inscricao);
        }

        @Override
        public int total() {
            return guardadas.size();
        }
    }

    /** SPY: funciona (ou finge) e, além disso, guarda o que recebeu para o teste conferir depois. */
    public static final class MensageiroSpy implements Mensageiro {
        public final List<String> enviados = new ArrayList<>();

        @Override
        public void enviar(String para, String assunto) {
            enviados.add(para + " | " + assunto);
        }
    }
}
// </region>
