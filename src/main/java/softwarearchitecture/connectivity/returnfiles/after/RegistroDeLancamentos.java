package softwarearchitecture.connectivity.returnfiles.after;

import softwarearchitecture.connectivity.returnfiles.Contas;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Os lançamentos já aplicados, pelo NSU de cada banco. É a garantia de que um lançamento credita uma vez só. */
public final class RegistroDeLancamentos {

    public enum Efeito {
        APLICADO,
        JA_APLICADO,
        CONFLITO
    }

    /** O mesmo NSU com conteúdo diferente: ninguém aplica nada até alguém olhar. */
    public record Conflito(Registro aplicado, Registro novo) {
    }

    private final Contas contas;
    private final Map<String, Registro> aplicados = new HashMap<>();
    private final List<Conflito> paraAnalise = new ArrayList<>();

    public RegistroDeLancamentos(Contas contas) {
        this.contas = contas;
    }

    // <region registro>
    public Efeito aplicar(Registro r) {
        Registro anterior = aplicados.get(r.chave());
        if (anterior != null) {
            if (anterior.equals(r)) {
                return Efeito.JA_APLICADO;                   // mesma linha, noutro arquivo ou noutra varredura
            }
            paraAnalise.add(new Conflito(anterior, r));
            return Efeito.CONFLITO;                          // mesmo NSU, outro valor: não aplica nada
        }
        // numa transação só: o crédito e a marca do NSU (em SQL, uma chave única em banco + nsu)
        contas.creditar(r.conta(), r.centavos(), r.chave());
        aplicados.put(r.chave(), r);
        return Efeito.APLICADO;
    }
    // </region>

    public List<Conflito> paraAnalise() {
        return List.copyOf(paraAnalise);
    }
}
