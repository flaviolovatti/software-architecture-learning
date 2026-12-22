package softwarearchitecture.connectivity.simulator;

import java.time.Duration;

/**
 * O que um banco oferece para lidar com a incerteza de um envio.
 *
 * @param aceitaChave      o banco deduplica pela chave de idempotência: a mesma chave não executa de novo
 * @param temConsulta      dá para perguntar ao banco se uma referência nossa foi executada
 * @param atrasoDaConsulta quanto tempo depois de executada a transferência aparece na consulta
 */
public record Capacidades(boolean aceitaChave, boolean temConsulta, Duration atrasoDaConsulta) {
}
