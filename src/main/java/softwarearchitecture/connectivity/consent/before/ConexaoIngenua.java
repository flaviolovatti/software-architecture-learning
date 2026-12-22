package softwarearchitecture.connectivity.consent.before;

import softwarearchitecture.connectivity.simulator.OpenFinanceDoBanco;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Antes: "conectado" é ter guardado o id do consentimento. A plataforma pede tudo todo dia, trata o 403 como
 * instabilidade do banco, mostra o que estiver no cache e, quando o cliente desconecta, só apaga o id.
 */
public final class ConexaoIngenua {

    private final OpenFinanceDoBanco banco;
    private final Map<String, String> conexoes = new LinkedHashMap<>();
    private final Map<String, Map<String, String>> cache = new HashMap<>();
    private int errosTemporarios;

    public ConexaoIngenua(OpenFinanceDoBanco banco) {
        this.banco = banco;
    }

    public void conectar(String cliente, String idNoBanco) {
        conexoes.put(cliente, idNoBanco);
    }

    // <region before>
    public void atualizar(String cliente) {
        String id = conexoes.get(cliente);
        if (id == null) {
            return;
        }
        for (String permissao : List.of("ACCOUNTS_BALANCES_READ", "ACCOUNTS_TRANSACTIONS_READ")) {  // pede tudo
            OpenFinanceDoBanco.Resposta r = banco.ler(id, permissao);
            if (r.status() == 200) {
                cache.computeIfAbsent(cliente, k -> new HashMap<>()).put(permissao, r.corpo());
            } else {
                errosTemporarios++;                       // "o banco está instável": tenta amanhã
            }
        }
    }

    public void desconectar(String cliente) {
        conexoes.remove(cliente);                         // some do app; no banco, segue autorizado
    }

    public Optional<String> exibir(String cliente, String permissao) {
        return Optional.ofNullable(cache.getOrDefault(cliente, Map.of()).get(permissao));   // o que tiver
    }
    // </region>

    public boolean temDados(String cliente) {
        return cache.containsKey(cliente);
    }

    public int errosTemporarios() {
        return errosTemporarios;
    }
}
