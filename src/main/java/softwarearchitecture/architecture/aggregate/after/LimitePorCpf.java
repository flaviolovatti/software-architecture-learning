package softwarearchitecture.architecture.aggregate.after;

import softwarearchitecture.architecture.aggregate.Compra;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A política que cuida de R2 fora da transação: lê as compras já gravadas, na ordem, e devolve as que
 * passaram do limite por CPF. Quem chama cancela e reembolsa. É a compensação que substitui a trava.
 */
public final class LimitePorCpf {

    private final int maximo;

    public LimitePorCpf(int maximo) {
        this.maximo = maximo;
    }

    // <region politica>
    public List<Compra> excedentes(List<Compra> gravadas) {
        Map<String, Integer> porCpf = new HashMap<>();
        List<Compra> cancelar = new ArrayList<>();
        for (Compra c : gravadas) {
            int depois = porCpf.getOrDefault(c.cpf(), 0) + c.qtd();
            if (depois > maximo) {
                cancelar.add(c);                    // a compra que passou do limite sai inteira
            } else {
                porCpf.put(c.cpf(), depois);
            }
        }
        return cancelar;
    }
    // </region>
}
