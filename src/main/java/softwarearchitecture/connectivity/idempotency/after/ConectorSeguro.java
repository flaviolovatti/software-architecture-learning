package softwarearchitecture.connectivity.idempotency.after;

import softwarearchitecture.connectivity.idempotency.after.Resposta.Situacao;
import softwarearchitecture.connectivity.simulator.Capacidades;
import softwarearchitecture.connectivity.simulator.PedidoDeTransferencia;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.connectivity.simulator.TempoEsgotado;

import java.time.Instant;

/** Fala com o banco usando o que ele oferece: chave de idempotência, consulta, ou nada. */
public final class ConectorSeguro {

    /** O que se conseguiu fazer com uma transferência DESCONHECIDA. */
    public enum Resolucao {
        /** A consulta achou a transferência: ela foi executada. */
        ENCONTRADA,
        /** A consulta não achou depois da janela, e o reenvio foi aceito. */
        REENVIADA,
        /** "Não encontrei", mas cedo demais para acreditar. */
        AGUARDA_JANELA,
        /** O banco não tem consulta: o arquivo de retorno do dia seguinte decide (exemplo 14). */
        AGUARDA_ARQUIVO,
        /** O reenvio também ficou sem resposta. */
        AINDA_DESCONHECIDA
    }

    private final SimuladorDeBancos sim;

    public ConectorSeguro(SimuladorDeBancos sim) {
        this.sim = sim;
    }

    // <region conector>
    /** Envia, e só repete às cegas onde o banco deduplica pela chave. Sem resposta não é recusa. */
    public Resposta enviar(String banco, PedidoDeTransferencia pedido) {
        boolean aceitaChave = sim.capacidades(banco).aceitaChave();
        PedidoDeTransferencia comChave = aceitaChave ? pedido.comChave(pedido.referencia()) : pedido;
        int tentativas = aceitaChave ? 3 : 1;
        for (int i = 0; i < tentativas; i++) {
            try {
                sim.enviar(banco, comChave);
                return new Resposta(pedido.referencia(), Situacao.ACEITA);
            } catch (TempoEsgotado e) {
                // pode ter executado: com chave, repetir é seguro; sem chave, não
            }
        }
        return new Resposta(pedido.referencia(), Situacao.DESCONHECIDA);
    }

    /** Tenta tirar uma transferência de DESCONHECIDA. Só reenvia quando o banco já teria como mostrá-la. */
    public Resolucao resolver(String banco, PedidoDeTransferencia pedido, Instant semRespostaDesde) {
        Capacidades c = sim.capacidades(banco);
        if (!c.temConsulta()) {
            return Resolucao.AGUARDA_ARQUIVO;
        }
        if (sim.consultar(banco, pedido.referencia()).isPresent()) {
            return Resolucao.ENCONTRADA;
        }
        if (sim.relogio().agora().isBefore(semRespostaDesde.plus(c.atrasoDaConsulta()))) {
            return Resolucao.AGUARDA_JANELA;
        }
        return enviar(banco, pedido).situacao() == Situacao.ACEITA ? Resolucao.REENVIADA : Resolucao.AINDA_DESCONHECIDA;
    }
    // </region>

    public Instant agora() {
        return sim.relogio().agora();
    }
}
