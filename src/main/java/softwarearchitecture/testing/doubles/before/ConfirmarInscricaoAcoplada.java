package softwarearchitecture.testing.doubles.before;

import softwarearchitecture.testing.doubles.after.Inscricao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** O caso de uso criando as suas próprias dependências: não há onde um teste possa trocar uma peça. */
public class ConfirmarInscricaoAcoplada {

    /** Contador de e-mails de verdade disparados, para a demo mostrar o efeito colateral. */
    public static int emailsReais = 0;
    private static final List<Inscricao> BANCO = new ArrayList<>();

    // <region before>
    public Inscricao executar(String aluno, String curso) {
        Inscricao inscricao = new Inscricao(aluno, curso, LocalDateTime.now());   // o relógio é o do sistema
        BANCO.add(inscricao);                                                      // o banco é o único que existe
        emailsReais++;                                                             // dispara e-mail de verdade
        return inscricao;
    }
    // </region>

    public static int total() {
        return BANCO.size();
    }
}
