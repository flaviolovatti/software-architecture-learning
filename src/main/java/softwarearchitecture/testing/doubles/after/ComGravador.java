package softwarearchitecture.testing.doubles.after;

import softwarearchitecture.testing.doubles.after.Portas.Auditoria;
import softwarearchitecture.testing.doubles.after.Portas.Inscricoes;
import softwarearchitecture.testing.doubles.after.Portas.Mensageiro;

// <region mock>
/**
 * MOCK: um dublê que carrega expectativas sobre COMO foi chamado. O teste não olha o resultado, olha a conversa:
 * quais métodos, em que ordem. É útil quando a interação é o resultado (enviar um e-mail), e frágil quando não é.
 */
public final class ComGravador {

    private ComGravador() {
    }

    public static Inscricoes inscricoes(Inscricoes real, Gravador g) {
        return new Inscricoes() {
            public boolean existe(String a, String c) { g.anotar("inscricoes.existe"); return real.existe(a, c); }
            public void salvar(Inscricao i) { g.anotar("inscricoes.salvar"); real.salvar(i); }
            public int total() { return real.total(); }
        };
    }

    public static Mensageiro mensageiro(Gravador g) {
        return (para, assunto) -> g.anotar("mensageiro.enviar");
    }

    public static Auditoria auditoria(Gravador g) {
        return evento -> g.anotar("auditoria.registrar");
    }
}
// </region>
