package softwarearchitecture.testing.doubles.after;

import java.time.LocalDateTime;

/** As quatro dependências do caso de uso, como interfaces pequenas. Cada uma é um ponto onde um teste pode trocar a peça. */
public final class Portas {

    private Portas() {
    }

    public interface Inscricoes {
        boolean existe(String aluno, String curso);

        /** Lança {@link IllegalStateException} se a inscrição já existir. */
        void salvar(Inscricao inscricao);

        int total();
    }

    public interface Mensageiro {
        void enviar(String para, String assunto);
    }

    public interface Relogio {
        LocalDateTime agora();
    }

    public interface Auditoria {
        void registrar(String evento);
    }
}
