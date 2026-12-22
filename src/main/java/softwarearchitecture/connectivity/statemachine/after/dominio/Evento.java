package softwarearchitecture.connectivity.statemachine.after.dominio;

// <region evento>
/** O que um retorno de banco significa para a plataforma, depois de traduzido na fronteira. */
public sealed interface Evento {

    Estado destino();

    record Aceita() implements Evento {
        public Estado destino() { return Estado.ENVIADA; }
    }

    record Liquidada() implements Evento {
        public Estado destino() { return Estado.LIQUIDADA; }
    }

    record Rejeitada(MotivoDeRecusa motivo) implements Evento {
        public Estado destino() { return Estado.REJEITADA; }
    }

    record Devolvida() implements Evento {
        public Estado destino() { return Estado.DEVOLVIDA; }
    }

    /** Switch exaustivo sobre a interface selada: um evento novo sem descrição não compila. */
    static String descrever(Evento e) {
        return switch (e) {
            case Aceita a -> "aceita";
            case Liquidada l -> "liquidada";
            case Rejeitada r -> "rejeitada (" + r.motivo() + ")";
            case Devolvida d -> "devolvida";
        };
    }
}
// </region>
