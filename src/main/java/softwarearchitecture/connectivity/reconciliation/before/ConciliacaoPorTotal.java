package softwarearchitecture.connectivity.reconciliation.before;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.simulator.LinhaDoExtrato;

import java.time.LocalDate;
import java.util.List;

/** Antes: compara o total que a plataforma mandou no dia com o total que o banco debitou no dia. */
public final class ConciliacaoPorTotal {

    private final LivroSimples livro;

    public ConciliacaoPorTotal(LivroSimples livro) {
        this.livro = livro;
    }

    // <region before-conciliacao>
    public String conferir(LocalDate dia, List<LinhaDoExtrato> extrato) {
        long debitadoPeloBanco = extrato.stream()
                .filter(l -> l.tipo() == LinhaDoExtrato.Tipo.DEBITO)   // tarifa e devolução "são outra coisa"
                .mapToLong(LinhaDoExtrato::centavos).sum();
        long diferenca = debitadoPeloBanco - livro.enviadoNoDia(dia);
        return diferenca == 0 ? "conciliado" : "diferença de " + Console.brl(diferenca);
    }
    // </region>
}
