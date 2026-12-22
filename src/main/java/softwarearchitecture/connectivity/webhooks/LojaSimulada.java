package softwarearchitecture.connectivity.webhooks;

import softwarearchitecture.connectivity.simulator.Endpoint;
import softwarearchitecture.connectivity.simulator.Relogio;
import softwarearchitecture.connectivity.simulator.RequisicaoHttp;
import softwarearchitecture.connectivity.simulator.RespostaHttp;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** O endpoint de uma loja cliente da plataforma: no ar, fora do ar até um horário, ou pendurado. */
public final class LojaSimulada implements Endpoint {

    private final String nome;
    private final Relogio relogio;
    private final Instant voltaAs;
    private final Duration demoraQuandoFora;
    private final List<String> recebidos = new ArrayList<>();
    private int requisicoes;

    private LojaSimulada(String nome, Relogio relogio, Instant voltaAs, Duration demoraQuandoFora) {
        this.nome = nome;
        this.relogio = relogio;
        this.voltaAs = voltaAs;
        this.demoraQuandoFora = demoraQuandoFora;
    }

    public static LojaSimulada noAr(String nome, Relogio relogio) {
        return new LojaSimulada(nome, relogio, Instant.MIN, Duration.ZERO);
    }

    /** Responde 503 na hora até {@code voltaAs}. */
    public static LojaSimulada foraDoArAte(String nome, Relogio relogio, Instant voltaAs) {
        return new LojaSimulada(nome, relogio, voltaAs, Duration.ofSeconds(1));
    }

    /** Não responde: cada requisição espera 10 s e termina em timeout, até {@code voltaAs}. */
    public static LojaSimulada penduradaAte(String nome, Relogio relogio, Instant voltaAs) {
        return new LojaSimulada(nome, relogio, voltaAs, Duration.ofSeconds(10));
    }

    @Override
    public RespostaHttp receber(RequisicaoHttp r) {
        requisicoes++;
        if (relogio.agora().isBefore(voltaAs)) {
            return new RespostaHttp(demoraQuandoFora.toSeconds() >= 10 ? 504 : 503, demoraQuandoFora);
        }
        recebidos.add(r.cabecalho("X-Evento"));
        return new RespostaHttp(200, Duration.ofSeconds(1));
    }

    public String nome() {
        return nome;
    }

    /** Os ids dos eventos que a loja recebeu, com repetições. */
    public List<String> recebidos() {
        return List.copyOf(recebidos);
    }

    public int requisicoes() {
        return requisicoes;
    }
}
