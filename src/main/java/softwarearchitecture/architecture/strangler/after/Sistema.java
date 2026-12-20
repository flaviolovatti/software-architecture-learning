package softwarearchitecture.architecture.strangler.after;

/** O contrato que o legado e o sistema novo cumprem. A fachada fala só com isto. */
public interface Sistema {
    Resposta atender(Requisicao requisicao);
}
