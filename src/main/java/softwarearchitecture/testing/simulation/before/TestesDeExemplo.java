package softwarearchitecture.testing.simulation.before;

import softwarearchitecture.connectivity.idempotency.after.ConectorSeguro.Resolucao;
import softwarearchitecture.connectivity.idempotency.after.Resposta.Situacao;
import softwarearchitecture.connectivity.simulator.Falha;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.testing.simulation.Transferencias;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Antes: testes de exemplo, cada um com as falhas escolhidas a dedo. São bons testes: cobrem cada caminho do
 * exemplo 12 que alguém pensou em cobrir. O que eles não cobrem é a combinação que ninguém pensou.
 */
public final class TestesDeExemplo {

    private TestesDeExemplo() {
    }

    // <region before>
    public static Map<String, Boolean> rodar(Function<SimuladorDeBancos, Transferencias> fabrica) {
        Map<String, Boolean> r = new LinkedHashMap<>();
        r.put("Cerrado perde a resposta: a consulta encontra", caso(fabrica, s -> {
            s.sim().programarFalhas(Falha.PERDE_RESPOSTA);
            boolean desconhecida = s.api().transferir("k-1", "Cerrado", "d-1", 10_000).situacao() == Situacao.DESCONHECIDA;
            s.sim().relogio().avancar(Duration.ofSeconds(31));
            return desconhecida && s.api().resolverPendentes().get("TRF-1") == Resolucao.ENCONTRADA && s.sim().execucoesDe("Cerrado", "TRF-1") == 1;
        }));
        r.put("Cerrado perde o pedido: reenvia depois da janela", caso(fabrica, s -> {
            s.sim().programarFalhas(Falha.PERDE_PEDIDO);
            s.api().transferir("k-1", "Cerrado", "d-1", 10_000);
            s.sim().relogio().avancar(Duration.ofSeconds(31));
            return s.api().resolverPendentes().get("TRF-1") == Resolucao.REENVIADA && s.sim().execucoesDe("Cerrado", "TRF-1") == 1;
        }));
        r.put("Cerrado: consultar cedo demais não reenvia", caso(fabrica, s -> {
            s.sim().programarFalhas(Falha.PERDE_PEDIDO);
            s.api().transferir("k-1", "Cerrado", "d-1", 10_000);
            s.sim().relogio().avancar(Duration.ofSeconds(5));
            return s.api().resolverPendentes().get("TRF-1") == Resolucao.AGUARDA_JANELA && s.sim().execucoesDe("Cerrado", "TRF-1") == 0;
        }));
        r.put("Aurora com chave: repetir é seguro", caso(fabrica, s -> {
            s.sim().programarFalhas(Falha.PERDE_RESPOSTA, Falha.PERDE_RESPOSTA);
            return s.api().transferir("k-1", "Aurora", "d-1", 10_000).situacao() == Situacao.ACEITA && s.sim().execucoesDe("Aurora", "TRF-1") == 1;
        }));
        r.put("Boreal sem consulta: espera o arquivo", caso(fabrica, s -> {
            s.sim().programarFalhas(Falha.PERDE_RESPOSTA);
            s.api().transferir("k-1", "Boreal", "d-1", 10_000);
            return s.api().resolverPendentes().get("TRF-1") == Resolucao.AGUARDA_ARQUIVO && s.sim().execucoesDe("Boreal", "TRF-1") == 1;
        }));
        r.put("o cliente repete a chave: mesma resposta, sem banco", caso(fabrica, s -> {
            s.api().transferir("k-1", "Aurora", "d-1", 10_000);
            s.api().transferir("k-1", "Aurora", "d-1", 10_000);
            return s.sim().execucoesDe("Aurora", "TRF-1") == 1;
        }));
        return r;
    }
    // </region>

    /** O teste que a semente da simulação virou: o caminho que nenhum caso acima percorre. */
    public static boolean aSementeVirouTeste(Function<SimuladorDeBancos, Transferencias> fabrica) {
        return caso(fabrica, s -> {
            // <region semente-vira-teste>
            s.sim().programarFalhas(Falha.PERDE_PEDIDO, Falha.PERDE_RESPOSTA);
            s.api().transferir("k-1", "Cerrado", "d-1", 10_000);          // o pedido se perde
            s.sim().relogio().avancar(Duration.ofSeconds(31));
            s.api().resolverPendentes();                                  // reenvia; o banco executa e a resposta se perde
            s.sim().relogio().avancar(Duration.ofSeconds(5));
            s.api().resolverPendentes();                                  // a consulta ainda não mostra o reenvio
            return s.sim().execucoesDe("Cerrado", "TRF-1") == 1;
            // </region>
        });
    }

    private record Cenario(SimuladorDeBancos sim, Transferencias api) {
    }

    private static boolean caso(Function<SimuladorDeBancos, Transferencias> fabrica, java.util.function.Predicate<Cenario> teste) {
        SimuladorDeBancos sim = new SimuladorDeBancos(1);
        return teste.test(new Cenario(sim, fabrica.apply(sim)));
    }
}
