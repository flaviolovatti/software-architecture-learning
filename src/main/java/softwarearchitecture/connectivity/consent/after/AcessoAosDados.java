package softwarearchitecture.connectivity.consent.after;

import softwarearchitecture.connectivity.simulator.OpenFinanceDoBanco;
import softwarearchitecture.connectivity.simulator.Relogio;

import java.util.Map;

/**
 * O único caminho para ler dados do banco. Pergunta ao consentimento antes de chamar, e traduz a resposta do banco
 * (uma ACL): um 403 que diz que o consentimento acabou encerra o agregado e apaga os dados, em vez de virar retry.
 */
public final class AcessoAosDados {

    /** Os motivos do padrão que querem dizer "acabou", traduzidos para o estado do agregado. */
    private static final Map<String, Consentimento.Estado> ENCERRAMENTOS = Map.of(
            "CUSTOMER_MANUALLY_REVOKED", Consentimento.Estado.REVOGADO,
            "CONSENT_MAX_DATE_REACHED", Consentimento.Estado.EXPIRADO,
            "CONSENT_EXPIRED", Consentimento.Estado.REJEITADO);

    private final OpenFinanceDoBanco banco;
    private final Relogio relogio;
    private final DadosDoCliente dados;

    public AcessoAosDados(OpenFinanceDoBanco banco, Relogio relogio, DadosDoCliente dados) {
        this.banco = banco;
        this.relogio = relogio;
        this.dados = dados;
    }

    // <region acesso>
    public Leitura ler(Consentimento c, Permissao permissao) {
        Consentimento.Decisao decisao = c.podeLer(permissao, relogio.agora());
        if (!decisao.permitida()) {
            if (c.estado() != Consentimento.Estado.AUTORIZADO) {
                dados.apagar(c.id());                            // expirou agora, por exemplo
            }
            return new Leitura(false, false, decisao.motivo());  // nem chama o banco
        }
        OpenFinanceDoBanco.Resposta r = banco.ler(c.idNoBanco(), permissao.codigo());
        if (r.status() == 200) {
            dados.guardar(c.id(), permissao, r.corpo());
            return new Leitura(true, true, r.corpo());
        }
        Consentimento.Estado fim = ENCERRAMENTOS.get(r.codigo());
        if (r.status() == 403 && fim != null) {                  // o banco diz que acabou: acabou
            c.encerrar(fim, "o banco respondeu " + r.codigo());
            dados.apagar(c.id());
        }
        return new Leitura(false, true, "HTTP " + r.status() + " " + r.codigo());
    }
    // </region>
}
