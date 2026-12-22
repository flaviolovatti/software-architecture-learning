package softwarearchitecture.connectivity.statemachine.after.integracao;

import softwarearchitecture.connectivity.simulator.MensagemDoBanco;

/** O banco mandou algo que a tradução não conhece. A fronteira falha em vez de escolher um significado. */
public final class CodigoDesconhecido extends RuntimeException {

    public CodigoDesconhecido(MensagemDoBanco m) {
        super(m.banco() + " mandou o código \"" + m.codigo() + "\""
                + (m.detalhe().isEmpty() ? "" : " com detalhe \"" + m.detalhe() + "\"") + ", que não tem tradução");
    }
}
