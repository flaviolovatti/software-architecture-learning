package softwarearchitecture.connectivity.consent.after;

import softwarearchitecture.connectivity.simulator.OpenFinanceDoBanco;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * O cliente revogou na plataforma: o efeito local é imediato, e avisar o banco vai para uma fila de saída,
 * repetida até o banco confirmar. Até lá, a plataforma já não lê nada, porque o agregado está revogado.
 */
public final class Revogacoes {

    private final OpenFinanceDoBanco banco;
    private final DadosDoCliente dados;
    private final Set<String> aAvisar = new LinkedHashSet<>();

    public Revogacoes(OpenFinanceDoBanco banco, DadosDoCliente dados) {
        this.banco = banco;
        this.dados = dados;
    }

    // <region revogar>
    public void clienteRevogou(Consentimento c) {
        if (c.encerrar(Consentimento.Estado.REVOGADO, "o cliente revogou na plataforma")) {
            dados.apagar(c.id());                                // na hora, sem esperar o banco
            if (c.idNoBanco() != null) {
                aAvisar.add(c.idNoBanco());                      // na mesma transação, numa fila de saída
            }
        }
    }

    /** Roda periodicamente: cada aviso é repetido até o banco responder 204. */
    public List<String> avisarOBanco() {
        List<String> ocorrencias = new ArrayList<>();
        for (String id : List.copyOf(aAvisar)) {
            int status = banco.revogarPelaReceptora(id).status();
            ocorrencias.add("DELETE " + id + " → " + status);
            if (status == 204) {
                aAvisar.remove(id);
            }
        }
        return ocorrencias;
    }
    // </region>

    public int pendentes() {
        return aAvisar.size();
    }
}
