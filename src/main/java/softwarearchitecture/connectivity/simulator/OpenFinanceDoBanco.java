package softwarearchitecture.connectivity.simulator;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * A API de consentimentos de um banco transmissor, inspirada no Open Finance Brasil (simplificada).
 *
 * A plataforma cria um consentimento com permissões e data de expiração (até 12 meses). O cliente autoriza no app
 * do banco em até 60 minutos. Depois, a plataforma lê os dados que o consentimento permite. O cliente pode revogar
 * no próprio banco, e a plataforma não é avisada: descobre na próxima chamada, que volta 403 com o motivo.
 * Os estados e códigos seguem o padrão: AWAITING_AUTHORISATION, AUTHORISED e REJECTED com o motivo.
 */
public final class OpenFinanceDoBanco {

    public static final Duration PRAZO_PARA_AUTORIZAR = Duration.ofMinutes(60);
    public static final Duration VALIDADE_MAXIMA = Duration.ofDays(365);

    public record Resposta(int status, String codigo, String corpo) {
    }

    private static final class Registro {
        final String cliente;
        final Set<String> permissoes;
        final Instant criadoEm;
        final Instant expiraEm;
        String status = "AWAITING_AUTHORISATION";
        String motivo = "";

        Registro(String cliente, Set<String> permissoes, Instant criadoEm, Instant expiraEm) {
            this.cliente = cliente;
            this.permissoes = Set.copyOf(permissoes);
            this.criadoEm = criadoEm;
            this.expiraEm = expiraEm;
        }
    }

    private final String banco;
    private final Relogio relogio;
    private final Map<String, Registro> consentimentos = new LinkedHashMap<>();
    private int sequencia;
    private int chamadas;
    private int recusadas;
    private int semPermissao;
    private int falhasDeRevogacao;

    OpenFinanceDoBanco(String banco, Relogio relogio) {
        this.banco = banco;
        this.relogio = relogio;
    }

    /** POST /consents: nasce aguardando a autorização do cliente. */
    public String criarConsentimento(String cliente, Set<String> permissoes, Instant expiraEm) {
        if (expiraEm.isAfter(relogio.agora().plus(VALIDADE_MAXIMA))) {
            throw new IllegalArgumentException("expiração além de 12 meses");
        }
        String id = "urn:" + banco.toLowerCase() + ":C" + (++sequencia);
        consentimentos.put(id, new Registro(cliente, permissoes, relogio.agora(), expiraEm));
        return id;
    }

    /** O cliente aprova no app do banco. Depois de 60 minutos, o consentimento já expirou. */
    public boolean clienteAutoriza(String id) {
        Registro r = consentimentos.get(id);
        if (!r.status.equals("AWAITING_AUTHORISATION")) {
            return false;
        }
        if (relogio.agora().isAfter(r.criadoEm.plus(PRAZO_PARA_AUTORIZAR))) {
            rejeitar(r, "CONSENT_EXPIRED");
            return false;
        }
        r.status = "AUTHORISED";
        return true;
    }

    /** O cliente revoga no app do banco. A plataforma não é avisada. */
    public void clienteRevogaNoBanco(String id) {
        Registro r = consentimentos.get(id);
        atualizar(r);
        if (r.status.equals("AUTHORISED")) {
            rejeitar(r, "CUSTOMER_MANUALLY_REVOKED");
        }
    }

    /** GET de um recurso. 200 com os dados, ou 403 com o motivo. */
    public Resposta ler(String id, String permissao) {
        chamadas++;
        Registro r = consentimentos.get(id);
        atualizar(r);
        if (!r.status.equals("AUTHORISED")) {
            recusadas++;
            return new Resposta(403, r.status.equals("REJECTED") ? r.motivo : r.status, "");
        }
        if (!r.permissoes.contains(permissao)) {
            recusadas++;
            semPermissao++;
            return new Resposta(403, "PERMISSION_NOT_GRANTED", "");
        }
        long centavos = 10_000 + Math.floorMod((r.cliente + permissao).hashCode(), 900_000);
        String corpo = permissao.equals("ACCOUNTS_BALANCES_READ")
                ? String.format(Locale.forLanguageTag("pt-BR"), "saldo de %s: R$ %,.2f", r.cliente, centavos / 100.0)
                : "extrato de " + r.cliente + ": " + (1 + centavos % 40) + " transações";
        return new Resposta(200, "", corpo);
    }

    /** DELETE /consents/{id}, pela plataforma. Pode falhar, se o cenário programou. */
    public Resposta revogarPelaReceptora(String id) {
        chamadas++;
        if (falhasDeRevogacao > 0) {
            falhasDeRevogacao--;
            return new Resposta(503, "", "");
        }
        Registro r = consentimentos.get(id);
        atualizar(r);
        if (r.status.equals("AUTHORISED") || r.status.equals("AWAITING_AUTHORISATION")) {
            rejeitar(r, "CUSTOMER_MANUALLY_REVOKED");
        }
        return new Resposta(204, "", "");
    }

    public void falharProximasRevogacoes(int n) {
        this.falhasDeRevogacao = n;
    }

    /** O estado no banco, com o motivo: a verdade que só o simulador vê sem chamar a API. */
    public String status(String id) {
        Registro r = consentimentos.get(id);
        atualizar(r);
        return r.status.equals("REJECTED") ? "REJECTED (" + r.motivo + ")" : r.status;
    }

    public boolean ativo(String id) {
        return status(id).equals("AUTHORISED");
    }

    public int chamadas() {
        return chamadas;
    }

    public int recusadas() {
        return recusadas;
    }

    /** Chamadas que pediram um dado que o cliente não consentiu. */
    public int semPermissao() {
        return semPermissao;
    }

    private void atualizar(Registro r) {
        if (r.status.equals("AUTHORISED") && !relogio.agora().isBefore(r.expiraEm)) {
            rejeitar(r, "CONSENT_MAX_DATE_REACHED");
        }
        if (r.status.equals("AWAITING_AUTHORISATION") && relogio.agora().isAfter(r.criadoEm.plus(PRAZO_PARA_AUTORIZAR))) {
            rejeitar(r, "CONSENT_EXPIRED");
        }
    }

    private static void rejeitar(Registro r, String motivo) {
        r.status = "REJECTED";
        r.motivo = motivo;
    }
}
