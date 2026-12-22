package softwarearchitecture.testing.simulation;

import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro.Resolucao;
import softwarearchitecture.connectivity.idempotency.after.Resposta;

import java.util.Map;

/** O que os testes exercitam: a API de transferências do exemplo 12, ou uma versão dela. */
public interface Transferencias {

    Resposta transferir(String chave, String banco, String destino, long centavos);

    Map<String, Resolucao> resolverPendentes();
}
