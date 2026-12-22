package softwarearchitecture.connectivity.webhooks.before;

import softwarearchitecture.connectivity.simulator.Endpoint;
import softwarearchitecture.connectivity.simulator.RequisicaoHttp;
import softwarearchitecture.connectivity.simulator.RespostaHttp;
import softwarearchitecture.connectivity.webhooks.Contas;
import softwarearchitecture.connectivity.webhooks.Credito;

import java.time.Duration;

/** O endpoint que recebe as notificações do banco e faz tudo dentro da requisição. */
public final class EndpointIngenuo implements Endpoint {

    private final Contas contas;
    private final AvisoIngenuo aviso;

    public EndpointIngenuo(Contas contas, AvisoIngenuo aviso) {
        this.contas = contas;
        this.aviso = aviso;
    }

    // <region before-entrada>
    @Override
    public RespostaHttp receber(RequisicaoHttp r) {
        // sem verificar a assinatura: "o firewall só deixa passar o IP do banco"
        Credito c = Credito.ler(r.corpo());
        contas.creditar(c.conta(), c.centavos());          // o efeito acontece aqui, a cada requisição
        Duration gasto = aviso.avisar(c);                  // e a loja é avisada antes de responder ao banco
        return new RespostaHttp(200, Duration.ofSeconds(1).plus(gasto));
    }
    // </region>
}
