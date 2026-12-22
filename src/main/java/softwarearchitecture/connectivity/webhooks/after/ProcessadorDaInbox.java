package softwarearchitecture.connectivity.webhooks.after;

import softwarearchitecture.connectivity.webhooks.Contas;
import softwarearchitecture.connectivity.webhooks.Credito;

/** Processa a inbox fora da requisição do banco. */
public final class ProcessadorDaInbox {

    private final Inbox inbox;
    private final Contas contas;
    private final FilaDeEntregas entregas;

    public ProcessadorDaInbox(Inbox inbox, Contas contas, FilaDeEntregas entregas) {
        this.inbox = inbox;
        this.contas = contas;
        this.entregas = entregas;
    }

    // <region processador>
    public int processarPendentes() {
        int processados = 0;
        for (Inbox.Entrada e : inbox.pendentes()) {
            Credito c = Credito.ler(e.corpo());
            // numa transação só: o crédito, o aviso agendado para a loja (outbox) e a marca de processada
            contas.creditar(c.conta(), c.centavos());
            entregas.agendar(c.conta(), c.id(), c.corpo());
            inbox.marcarProcessada(e.idEvento());
            processados++;
        }
        return processados;
    }
    // </region>
}
