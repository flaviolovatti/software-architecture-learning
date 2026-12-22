package softwarearchitecture.connectivity.statemachine.after.integracao;

import softwarearchitecture.connectivity.simulator.MensagemDoBanco;
import softwarearchitecture.connectivity.statemachine.after.dominio.Evento;

/** A camada anticorrupção de um banco: o único lugar que conhece os códigos dele. Um banco novo é uma classe nova. */
public interface TradutorDeStatus {

    String banco();

    /** Traduz o retorno para um evento canônico, ou lança {@link CodigoDesconhecido}. Nunca adivinha. */
    Evento traduzir(MensagemDoBanco mensagem);
}
