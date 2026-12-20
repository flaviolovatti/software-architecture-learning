package softwarearchitecture.architecture.clean.after.adapters;

import softwarearchitecture.architecture.clean.after.domain.Reserva;
import softwarearchitecture.architecture.clean.after.usecase.ReservarSala;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Segundo adaptador de saída: guarda como linhas de tabela, parecido com o que um banco faria. */
public final class LinhasDeTabela implements ReservarSala.Reservas {

    private final List<String[]> tabela = new ArrayList<>();

    @Override
    public List<Reserva> daSala(String sala) {
        return tabela.stream().filter(l -> l[0].equals(sala))
                .map(l -> new Reserva(l[0], l[1], LocalDateTime.parse(l[2]), Duration.ofMinutes(Long.parseLong(l[3]))))
                .toList();
    }

    @Override
    public void salvar(Reserva r) {
        tabela.add(new String[]{r.sala(), r.pessoa(), r.inicio().toString(), String.valueOf(r.duracao().toMinutes())});
    }
}
