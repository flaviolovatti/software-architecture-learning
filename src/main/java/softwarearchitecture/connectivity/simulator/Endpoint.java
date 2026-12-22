package softwarearchitecture.connectivity.simulator;

/** Quem recebe um webhook: a plataforma, quando o banco notifica, ou a loja, quando a plataforma avisa. */
@FunctionalInterface
public interface Endpoint {

    RespostaHttp receber(RequisicaoHttp requisicao);
}
