package softwarearchitecture.connectivity.reconciliation.after;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.simulator.LinhaDoExtrato;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static softwarearchitecture.connectivity.reconciliation.after.Resultado.TipoDeQuebra.DIVERGENCIA;
import static softwarearchitecture.connectivity.reconciliation.after.Resultado.TipoDeQuebra.SO_NA_PLATAFORMA;
import static softwarearchitecture.connectivity.reconciliation.after.Resultado.TipoDeQuebra.SO_NO_BANCO;

/**
 * Depois: concilia item a item, pela referência, e com a janela do contrato. O que bate é efetivado; tarifa dentro
 * do contrato e devolução se resolvem sozinhas; o que ainda não venceu está em trânsito; o resto é quebra.
 */
public final class Conciliador {

    private final Livro livro;
    private final ContratoDeLiquidacao contrato;

    public Conciliador(Livro livro, ContratoDeLiquidacao contrato) {
        this.livro = livro;
        this.contrato = contrato;
    }

    // <region conciliar>
    public Resultado conciliar(LocalDate dia, List<LinhaDoExtrato> extrato) {
        Resultado r = new Resultado(dia);
        for (LinhaDoExtrato l : extrato) {
            Optional<Transferencia> t = livro.buscar(l.referencia());
            if (t.isEmpty()) {
                r.quebra(SO_NO_BANCO, l.referencia(), l.centavos(), "nenhuma transferência nossa com essa referência");
                continue;
            }
            Livro.Estado estado = livro.estado(l.referencia());
            switch (l.tipo()) {
                case DEBITO -> {
                    if (estado != Livro.Estado.PENDENTE) {
                        livro.registrarExecucaoAMais(l.referencia());
                        r.quebra(SO_NO_BANCO, l.referencia(), l.centavos(), "executada de novo: pedir a devolução ao banco");
                    } else if (l.centavos() != t.get().centavos()) {
                        r.quebra(DIVERGENCIA, l.referencia(), l.centavos(), "mandamos " + Console.brl(t.get().centavos()));
                    } else {
                        livro.efetivar(l.referencia());                       // pendente → efetivada
                        r.conciliada();
                    }
                }
                case TARIFA -> {
                    long contratada = contrato.tarifa(t.get().operacao());
                    if (l.centavos() == contratada) {
                        livro.lancarTarifa(l.centavos());                     // dentro do contrato: sozinha
                        r.tarifa();
                    } else {
                        r.quebra(DIVERGENCIA, l.referencia(), l.centavos(), "tarifa fora do contrato, que diz " + Console.brl(contratada));
                    }
                }
                case DEVOLUCAO -> {
                    if (livro.resolverExecucaoAMais(l.referencia())) {
                        r.devolucaoDeCopia();                                 // voltou a execução a mais
                    } else if (estado == Livro.Estado.EFETIVADA) {
                        livro.estornar(l.referencia(), "devolvida pelo banco de destino");   // o dinheiro volta
                        r.devolucao();
                    } else {
                        r.quebra(SO_NO_BANCO, l.referencia(), l.centavos(), "devolução de uma transferência " + estado);
                    }
                }
            }
        }
        for (Transferencia t : livro.pendentes()) {
            if (t.liquidacaoEsperada().isAfter(dia)) {
                r.emTransito(t);                                              // ainda no prazo: não é quebra
            } else {
                r.quebra(SO_NA_PLATAFORMA, t.referencia(), t.centavos(),
                        "devia ter liquidado em " + t.liquidacaoEsperada().format(Resultado.DIA) + ": confirmar com o banco");
            }
        }
        return r;
    }
    // </region>
}
