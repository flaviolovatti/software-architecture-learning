package softwarearchitecture.connectivity.statemachine.after.integracao;

import softwarearchitecture.connectivity.simulator.MensagemDoBanco;
import softwarearchitecture.connectivity.statemachine.after.dominio.Evento;
import softwarearchitecture.connectivity.statemachine.after.dominio.MotivoDeRecusa;

/** Aurora: códigos granulares e motivo da recusa no detalhe. */
public final class AclAurora implements TradutorDeStatus {

    @Override
    public String banco() {
        return "Aurora";
    }

    @Override
    public Evento traduzir(MensagemDoBanco m) {
        return switch (m.codigo()) {
            case "RCVD", "ACSP" -> new Evento.Aceita();       // dois códigos do banco, um estado nosso
            case "ACSC" -> new Evento.Liquidada();
            case "RTRN" -> new Evento.Devolvida();
            case "RJCT" -> new Evento.Rejeitada(switch (m.detalhe()) {
                case "AC01" -> MotivoDeRecusa.CONTA_INVALIDA;
                case "AC04" -> MotivoDeRecusa.CONTA_ENCERRADA;
                case "AM04" -> MotivoDeRecusa.SALDO_INSUFICIENTE;
                default -> throw new CodigoDesconhecido(m);
            });
            default -> throw new CodigoDesconhecido(m);
        };
    }
}
