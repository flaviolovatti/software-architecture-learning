package softwarearchitecture.connectivity.simulator;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * A API de transferências de um banco vista como capacidade: quantas chamadas por segundo ela atende.
 *
 * Até a capacidade, toda chamada é atendida em 1 s. Acima dela, o banco não recusa só o excedente: ele piora para
 * todos (filas internas, conexões presas), e atende {@code capacidade² / chamadas}. Quem não é atendido espera o
 * tempo-limite de 5 s. É essa queda que transforma excesso de repetições numa tempestade que se sustenta sozinha.
 * O cenário pode degradar a capacidade por um período: é o "conector quente".
 */
public final class ApiSobCarga {

    public static final Duration TEMPO_LIMITE = Duration.ofSeconds(5);

    /** O que aconteceu num segundo, para medir quando o banco voltou ao normal. */
    public record Segundo(Instant instante, int chamadas, int atendidas, int capacidade) {
    }

    private record Degradacao(Instant desde, Instant ate, int capacidade) {
    }

    private final String banco;
    private final int capacidadeNominal;
    private final Relogio relogio;
    private final List<Degradacao> degradacoes = new ArrayList<>();
    private final List<Segundo> historico = new ArrayList<>();

    ApiSobCarga(String banco, int capacidadeNominal, Relogio relogio) {
        this.banco = banco;
        this.capacidadeNominal = capacidadeNominal;
        this.relogio = relogio;
    }

    public String banco() {
        return banco;
    }

    /** A capacidade combinada com o banco, a que a plataforma conhece e divide entre as células. */
    public int capacidadeNominal() {
        return capacidadeNominal;
    }

    /** De {@code desde} até {@code ate}, o banco só atende {@code capacidade} chamadas por segundo. */
    public void degradar(Instant desde, Instant ate, int capacidade) {
        degradacoes.add(new Degradacao(desde, ate, capacidade));
    }

    public int capacidade() {
        Instant agora = relogio.agora();
        return degradacoes.stream()
                .filter(d -> !agora.isBefore(d.desde()) && agora.isBefore(d.ate()))
                .mapToInt(Degradacao::capacidade)
                .min()
                .orElse(capacidadeNominal);
    }

    /** Todas as chamadas deste segundo, de todas as células: devolve quantas o banco atende. */
    public int atender(int chamadas) {
        int capacidade = capacidade();
        int atendidas = chamadas <= capacidade ? chamadas : (int) ((long) capacidade * capacidade / chamadas);
        historico.add(new Segundo(relogio.agora(), chamadas, atendidas, capacidade));
        return atendidas;
    }

    public List<Segundo> historico() {
        return List.copyOf(historico);
    }
}
