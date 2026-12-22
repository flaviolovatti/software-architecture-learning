package softwarearchitecture.connectivity.statemachine.after;

import softwarearchitecture.connectivity.simulator.MensagemDoBanco;
import softwarearchitecture.connectivity.statemachine.after.dominio.Efeito;
import softwarearchitecture.connectivity.statemachine.after.dominio.Evento;
import softwarearchitecture.connectivity.statemachine.after.dominio.Transferencia;
import softwarearchitecture.connectivity.statemachine.after.integracao.CodigoDesconhecido;
import softwarearchitecture.connectivity.statemachine.after.integracao.TradutorDeStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Recebe os retornos dos bancos: traduz na fronteira, aplica no agregado e separa o que precisa de uma pessoa. */
public final class ServicoDeTransferencias {

    /** O que um retorno virou: a tradução (ou o motivo de não ter tradução) e o efeito no estado. */
    public record Recebimento(String traducao, Efeito efeito) {
    }

    private final Map<String, TradutorDeStatus> tradutores = new HashMap<>();
    private final List<String> filaDeAnalise = new ArrayList<>();

    public ServicoDeTransferencias(List<TradutorDeStatus> tradutores) {
        tradutores.forEach(t -> this.tradutores.put(t.banco(), t));
    }

    // <region servico>
    public Recebimento receber(Transferencia t, MensagemDoBanco m) {
        Evento evento;
        try {
            evento = tradutores.get(m.banco()).traduzir(m);
        } catch (CodigoDesconhecido e) {
            filaDeAnalise.add(t.id() + ": " + e.getMessage());
            return new Recebimento("sem tradução", Efeito.SEM_TRADUCAO);
        }
        Efeito efeito = t.aplicar(evento);
        if (efeito == Efeito.CONFLITO) {
            filaDeAnalise.add(t.id() + ": " + Evento.descrever(evento) + " contradiz o estado " + t.estado());
        }
        return new Recebimento(Evento.descrever(evento), efeito);
    }
    // </region>

    public List<String> filaDeAnalise() {
        return List.copyOf(filaDeAnalise);
    }
}
