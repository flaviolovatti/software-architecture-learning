package softwarearchitecture.testing.simulation;

import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro;
import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro.Resolucao;
import softwarearchitecture.connectivity.idempotency.after.Resposta;
import softwarearchitecture.connectivity.idempotency.after.ServicoDeTransferencias;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.util.Map;

/** O serviço de transferências do exemplo 12, sem mudar nada. */
public final class Exemplo12 implements Transferencias {

    private final ServicoDeTransferencias servico;

    public Exemplo12(SimuladorDeBancos sim) {
        this.servico = new ServicoDeTransferencias(new ConectorSeguro(sim));
    }

    @Override
    public Resposta transferir(String chave, String banco, String destino, long centavos) {
        return servico.transferir(chave, banco, destino, centavos);
    }

    @Override
    public Map<String, Resolucao> resolverPendentes() {
        return servico.resolverPendentes();
    }
}
