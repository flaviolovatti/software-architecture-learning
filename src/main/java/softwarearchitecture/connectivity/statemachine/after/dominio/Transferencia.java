package softwarearchitecture.connectivity.statemachine.after.dominio;

import java.util.ArrayList;
import java.util.List;

/** Agregado: a transferência só muda de estado por {@link #aplicar(Evento)}. */
public final class Transferencia {

    private final String id;
    private final String banco;
    private Estado estado = Estado.CRIADA;
    private MotivoDeRecusa motivo;                 // só quando REJEITADA
    private final List<Estado> historico = new ArrayList<>(List.of(Estado.CRIADA));

    public Transferencia(String id, String banco) {
        this.id = id;
        this.banco = banco;
    }

    // <region aplicar>
    /**
     * A única porta para mudar o estado, com três respostas possíveis:
     * o evento leva adiante, é repetido ou atrasado (o estado já passou por ali),
     * ou contradiz o que já aconteceu. Nos dois últimos casos, nada muda.
     */
    public Efeito aplicar(Evento evento) {
        Estado destino = evento.destino();
        if (destino == estado || destino.ficouParaTrasDe(estado)) {
            return Efeito.IGNORADO;
        }
        if (!estado.proximos().contains(destino)) {
            return Efeito.CONFLITO;
        }
        estado = destino;
        historico.add(destino);
        if (evento instanceof Evento.Rejeitada r) {
            motivo = r.motivo();
        }
        return Efeito.APLICADO;
    }

    /** Reenviar só faz sentido numa recusa que pode mudar. Uma liquidada nunca oferece reenvio. */
    public boolean podeReenviar() {
        return estado == Estado.REJEITADA && motivo.podeReenviar();
    }
    // </region>

    public String id() {
        return id;
    }

    public String banco() {
        return banco;
    }

    public Estado estado() {
        return estado;
    }

    public List<Estado> historico() {
        return List.copyOf(historico);
    }
}
