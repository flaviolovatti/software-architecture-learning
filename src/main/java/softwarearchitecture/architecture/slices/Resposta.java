package softwarearchitecture.architecture.slices;

/** O que a API devolve para um comando: o id, ou o motivo da recusa. */
public record Resposta(long id, String recusa) {

    public static Resposta ok(long id) {
        return new Resposta(id, null);
    }

    public static Resposta recusada(String motivo) {
        return new Resposta(0, motivo);
    }

    public boolean aceita() {
        return recusa == null;
    }
}
