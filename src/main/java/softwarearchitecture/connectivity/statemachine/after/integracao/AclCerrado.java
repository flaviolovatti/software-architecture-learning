package softwarearchitecture.connectivity.statemachine.after.integracao;

import softwarearchitecture.connectivity.simulator.MensagemDoBanco;
import softwarearchitecture.connectivity.statemachine.after.dominio.Evento;
import softwarearchitecture.connectivity.statemachine.after.dominio.MotivoDeRecusa;

/** Cerrado: códigos numéricos, e o mesmo código muda de significado conforme a operação. */
public final class AclCerrado implements TradutorDeStatus {

    @Override
    public String banco() {
        return "Cerrado";
    }

    // <region acl>
    @Override
    public Evento traduzir(MensagemDoBanco m) {
        return switch (m.codigo()) {
            case "00" -> new Evento.Aceita();
            case "01" -> new Evento.Liquidada();
            case "02" -> switch (m.operacao()) {                 // o mesmo código, dois significados
                case INSTANTANEA -> new Evento.Devolvida();
                case CONVENCIONAL -> new Evento.Aceita();        // aguardando a janela de liquidação
            };
            case "04" -> new Evento.Devolvida();
            case "09" -> new Evento.Rejeitada(switch (m.detalhe()) {
                case "motivo=1" -> MotivoDeRecusa.CONTA_INVALIDA;
                case "motivo=2" -> MotivoDeRecusa.CONTA_ENCERRADA;
                case "motivo=3" -> MotivoDeRecusa.SALDO_INSUFICIENTE;
                default -> throw new CodigoDesconhecido(m);
            });
            default -> throw new CodigoDesconhecido(m);          // código novo: falha na fronteira
        };
    }
    // </region>
}
