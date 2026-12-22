package softwarearchitecture.connectivity.consent.after;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

/**
 * O agregado: o consentimento de um cliente para a plataforma ler dados de um banco. Ele guarda as regras, e
 * ninguém lê dado nenhum sem perguntar a ele. As permissões não mudam: ampliar é pedir um consentimento novo.
 */
public final class Consentimento {

    public enum Estado {
        AGUARDANDO_AUTORIZACAO,
        AUTORIZADO,
        REJEITADO,
        REVOGADO,
        EXPIRADO;

        boolean terminal() {
            return this == REJEITADO || this == REVOGADO || this == EXPIRADO;
        }
    }

    public record Decisao(boolean permitida, String motivo) {
        static final Decisao PERMITIDA = new Decisao(true, "");
    }

    public static final Duration VALIDADE_MAXIMA = Duration.ofDays(365);
    public static final Duration PRAZO_PARA_AUTORIZAR = Duration.ofMinutes(60);
    public static final Duration AVISO_DE_RENOVACAO = Duration.ofDays(30);

    private final String id;
    private final String cliente;
    private final Set<Permissao> permissoes;
    private final Instant criadoEm;
    private final Instant expiraEm;
    private String idNoBanco;
    private Estado estado = Estado.AGUARDANDO_AUTORIZACAO;
    private String motivo = "";
    private boolean renovacaoAvisada;

    private Consentimento(String id, String cliente, Set<Permissao> permissoes, Instant criadoEm, Instant expiraEm) {
        this.id = id;
        this.cliente = cliente;
        this.permissoes = Set.copyOf(permissoes);
        this.criadoEm = criadoEm;
        this.expiraEm = expiraEm;
    }

    // <region agregado>
    public static Consentimento solicitar(String id, String cliente, Set<Permissao> permissoes, Instant agora, Duration validade) {
        if (permissoes.isEmpty()) {
            throw new IllegalArgumentException("um consentimento sem permissão não serve para nada");
        }
        if (validade.compareTo(VALIDADE_MAXIMA) > 0) {
            throw new IllegalArgumentException("validade máxima de 12 meses");
        }
        return new Consentimento(id, cliente, EnumSet.copyOf(permissoes), agora, agora.plus(validade));
    }

    public void autorizado(String idNoBanco, Instant agora) {
        exigir(Estado.AGUARDANDO_AUTORIZACAO);
        if (agora.isAfter(criadoEm.plus(PRAZO_PARA_AUTORIZAR))) {
            encerrar(Estado.REJEITADO, "não autorizado em 60 minutos");
            return;
        }
        this.idNoBanco = idNoBanco;
        this.estado = Estado.AUTORIZADO;
    }

    /** A pergunta que vem antes de qualquer leitura. Responder já move o estado, se o prazo venceu. */
    public Decisao podeLer(Permissao permissao, Instant agora) {
        if (estado == Estado.AUTORIZADO && !agora.isBefore(expiraEm)) {
            encerrar(Estado.EXPIRADO, "chegou à data de expiração");
        }
        if (estado != Estado.AUTORIZADO) {
            return new Decisao(false, "consentimento " + estado + (motivo.isEmpty() ? "" : ": " + motivo));
        }
        if (!permissoes.contains(permissao)) {
            return new Decisao(false, "o cliente não consentiu " + permissao);
        }
        return Decisao.PERMITIDA;
    }

    /** Revogar e expirar são definitivos; repetir não muda nada, e a resposta diz se mudou. */
    public boolean encerrar(Estado novo, String porque) {
        if (!novo.terminal()) {
            throw new IllegalArgumentException(novo + " não encerra um consentimento");
        }
        if (estado.terminal()) {
            return false;
        }
        estado = novo;
        motivo = porque;
        return true;
    }

    /** Uma vez por consentimento, 30 dias antes de expirar. */
    public boolean avisarRenovacao(Instant agora) {
        if (estado != Estado.AUTORIZADO || renovacaoAvisada || agora.isBefore(expiraEm.minus(AVISO_DE_RENOVACAO))) {
            return false;
        }
        renovacaoAvisada = true;
        return true;
    }
    // </region>

    private void exigir(Estado esperado) {
        if (estado != esperado) {
            throw new IllegalStateException(id + " está " + estado + ", não " + esperado);
        }
    }

    public String id() {
        return id;
    }

    public String cliente() {
        return cliente;
    }

    public String idNoBanco() {
        return idNoBanco;
    }

    public Set<Permissao> permissoes() {
        return permissoes;
    }

    public Estado estado() {
        return estado;
    }

    public String motivo() {
        return motivo;
    }

    public Instant expiraEm() {
        return expiraEm;
    }
}
