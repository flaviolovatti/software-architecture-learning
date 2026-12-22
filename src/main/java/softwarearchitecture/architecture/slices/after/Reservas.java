package softwarearchitecture.architecture.slices.after;

import softwarearchitecture.architecture.slices.Banco;
import softwarearchitecture.architecture.slices.Reserva;

import java.util.List;

/** O acesso à tabela, fino de propósito: ler e gravar. Cada fatia escreve a própria consulta. */
public final class Reservas {

    private final Banco banco;

    public Reservas(Banco banco) {
        this.banco = banco;
    }

    public long novoId() {
        return banco.novoId();
    }

    public void gravar(Reserva r) {
        banco.gravar(r);
    }

    public Reserva ler(long id) {
        return banco.ler(id);
    }

    public List<Reserva> daSala(String sala) {
        return banco.todas().stream().filter(r -> r.sala().equals(sala)).toList();
    }
}
