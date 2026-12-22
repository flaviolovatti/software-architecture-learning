package softwarearchitecture.architecture.slices.before.repository;

import softwarearchitecture.architecture.slices.Banco;
import softwarearchitecture.architecture.slices.Reserva;

import java.util.List;

/** O repositório da entidade: um para todas as funcionalidades, com os métodos que cada uma foi pedindo. */
public final class ReservaRepository {

    private final Banco banco;

    public ReservaRepository(Banco banco) {
        this.banco = banco;
    }

    public long proximoId() {
        return banco.novoId();
    }

    public void salvar(Reserva r) {
        banco.gravar(r);
    }

    public Reserva buscar(long id) {
        return banco.ler(id);
    }

    public List<Reserva> daSala(String sala) {
        return banco.todas().stream().filter(r -> r.sala().equals(sala)).toList();
    }
}
