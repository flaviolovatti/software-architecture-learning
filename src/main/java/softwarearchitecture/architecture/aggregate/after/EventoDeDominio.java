package softwarearchitecture.architecture.aggregate.after;

// <region events>
/** Fatos que aconteceram no domínio, no passado. Records selados: o compilador confere o switch dos handlers. */
public sealed interface EventoDeDominio {

    record IngressosVendidos(String eventoId, String comprador, int quantidade) implements EventoDeDominio {
    }

    record EventoEsgotado(String eventoId) implements EventoDeDominio {
    }

    /** Um handler que reage a cada tipo de fato; esquecer um tipo é erro de compilação. */
    static String descrever(EventoDeDominio e) {
        return switch (e) {
            case IngressosVendidos v -> v.comprador() + " comprou " + v.quantidade() + " ingresso(s)";
            case EventoEsgotado x -> "o evento " + x.eventoId() + " esgotou";
        };
    }
}
// </region>
