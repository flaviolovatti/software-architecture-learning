package softwarearchitecture.architecture.parallelrun.before;

import java.util.Map;

/**
 * Antes: no dia do corte, o motor novo passa a pagar direto. Quem confere é o vendedor, depois do pagamento.
 * O total pago é o que o motor novo calculou, sem comparação com o legado.
 */
public final class PagamentoDireto {

    public static long pagar(Map<String, Long> comissoesDoMotorNovo) {
        return comissoesDoMotorNovo.values().stream().mapToLong(Long::longValue).sum();
    }
}
