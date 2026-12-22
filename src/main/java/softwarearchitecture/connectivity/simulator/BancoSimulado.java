package softwarearchitecture.connectivity.simulator;

/** Um banco do simulador: sabe descrever um fato no seu próprio dialeto. */
public interface BancoSimulado {

    String nome();

    Status descrever(Fato fato, Operacao operacao);

    /** Chave de idempotência e consulta: o que este banco oferece quando um envio fica sem resposta. */
    Capacidades capacidades();

    record Status(String codigo, String detalhe) {
    }
}
