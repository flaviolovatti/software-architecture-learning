package softwarearchitecture.connectivity.statemachine.after.integracao;

import softwarearchitecture.connectivity.simulator.MensagemDoBanco;
import softwarearchitecture.connectivity.statemachine.after.dominio.Evento;
import softwarearchitecture.connectivity.statemachine.after.dominio.MotivoDeRecusa;

import java.util.Locale;

/** Boreal: só "OK" e "ERRO", com o motivo em texto livre. */
public final class AclBoreal implements TradutorDeStatus {

    @Override
    public String banco() {
        return "Boreal";
    }

    @Override
    public Evento traduzir(MensagemDoBanco m) {
        return switch (m.codigo()) {
            // "OK" é aceite, não liquidação. A tradução não pode inventar informação que o banco não deu:
            // a liquidação do Boreal chega pelo arquivo de retorno (exemplo 14).
            case "OK" -> new Evento.Aceita();
            case "ERRO" -> new Evento.Rejeitada(switch (m.detalhe().strip().toLowerCase(Locale.ROOT)) {
                case "conta invalida" -> MotivoDeRecusa.CONTA_INVALIDA;
                case "conta encerrada" -> MotivoDeRecusa.CONTA_ENCERRADA;
                case "saldo insuficiente" -> MotivoDeRecusa.SALDO_INSUFICIENTE;
                default -> throw new CodigoDesconhecido(m);
            });
            default -> throw new CodigoDesconhecido(m);
        };
    }
}
