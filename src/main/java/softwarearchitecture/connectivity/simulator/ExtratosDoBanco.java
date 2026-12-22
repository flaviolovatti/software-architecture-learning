package softwarearchitecture.connectivity.simulator;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * O extrato de liquidação de um banco, dia a dia, gerado a partir do que ele de fato executou.
 *
 * Regras do banco: a transferência instantânea liquida no mesmo dia; a convencional (TED) liquida no mesmo dia se
 * foi aceita até 16:30, senão no próximo dia útil, e cobra R$ 8,50 de tarifa. Uma devolução aparece no dia útil
 * seguinte ao da liquidação. O extrato de um dia só fica pronto no fim dele.
 */
public final class ExtratosDoBanco {

    public static final LocalTime CORTE_DA_TED = LocalTime.of(16, 30);
    public static final long TARIFA_DA_TED = 850;

    private final String banco;
    private final SimuladorDeBancos simulador;
    private final Set<String> devolvidas = new HashSet<>();
    private final Map<String, Long> tarifasDiferentes = new HashMap<>();
    private final Map<Integer, Boolean> sorteadas = new HashMap<>();
    private double chanceDeDevolucao;

    ExtratosDoBanco(String banco, SimuladorDeBancos simulador) {
        this.banco = banco;
        this.simulador = simulador;
    }

    /** O banco de destino vai devolver esta transferência. */
    public void devolver(String referencia) {
        devolvidas.add(referencia);
    }

    /** Cada execução é devolvida com esta chance, sorteada pela semente na primeira vez que o extrato a vê. */
    public void devolverComChance(double chance) {
        this.chanceDeDevolucao = chance;
    }

    /** O banco cobra outra tarifa por esta transferência, fora do contrato. */
    public void cobrarTarifa(String referencia, long centavos) {
        tarifasDiferentes.put(referencia, centavos);
    }

    public List<LinhaDoExtrato> extrato(LocalDate dia) {
        List<LinhaDoExtrato> linhas = new ArrayList<>();
        List<SimuladorDeBancos.Execucao> execucoes = simulador.execucoes();
        for (int i = 0; i < execucoes.size(); i++) {
            SimuladorDeBancos.Execucao e = execucoes.get(i);
            if (!e.banco().equals(banco)) {
                continue;
            }
            PedidoDeTransferencia p = e.pedido();
            LocalDate liquidacao = liquidacao(p.operacao(), e.instante().atOffset(ZoneOffset.UTC).toLocalDateTime().toLocalDate(),
                    e.instante().atOffset(ZoneOffset.UTC).toLocalTime());
            if (liquidacao.equals(dia)) {
                linhas.add(new LinhaDoExtrato(dia, p.referencia(), LinhaDoExtrato.Tipo.DEBITO, p.centavos()));
                if (p.operacao() == Operacao.CONVENCIONAL) {
                    linhas.add(new LinhaDoExtrato(dia, p.referencia(), LinhaDoExtrato.Tipo.TARIFA,
                            tarifasDiferentes.getOrDefault(p.referencia(), TARIFA_DA_TED)));
                }
            }
            if (proximoDiaUtil(liquidacao).equals(dia) && devolvida(i, p.referencia())) {
                linhas.add(new LinhaDoExtrato(dia, p.referencia(), LinhaDoExtrato.Tipo.DEVOLUCAO, p.centavos()));
            }
        }
        return linhas;
    }

    private boolean devolvida(int execucao, String referencia) {
        if (devolvidas.contains(referencia)) {
            return true;
        }
        return sorteadas.computeIfAbsent(execucao, k -> simulador.sortear(chanceDeDevolucao));
    }

    private static LocalDate liquidacao(Operacao operacao, LocalDate dia, LocalTime hora) {
        if (operacao == Operacao.CONVENCIONAL && hora.isAfter(CORTE_DA_TED)) {
            return proximoDiaUtil(dia);
        }
        return dia;
    }

    public static LocalDate proximoDiaUtil(LocalDate dia) {
        LocalDate d = dia.plusDays(1);
        while (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) {
            d = d.plusDays(1);
        }
        return d;
    }
}
