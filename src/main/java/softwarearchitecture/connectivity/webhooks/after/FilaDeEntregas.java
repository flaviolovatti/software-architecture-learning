package softwarearchitecture.connectivity.webhooks.after;

import softwarearchitecture.connectivity.simulator.Endpoint;
import softwarearchitecture.connectivity.simulator.Relogio;
import softwarearchitecture.connectivity.simulator.RespostaHttp;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.LongUnaryOperator;

/** Os avisos que a plataforma deve às lojas: entregues pelo menos uma vez, com backoff e fila de mortas. */
public final class FilaDeEntregas {

    public static final int MAX_TENTATIVAS = 6;
    public static final Duration LIMITE_DE_ESPERA = Duration.ofSeconds(5);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneOffset.UTC);

    public record Entrega(String loja, String idEvento, String corpo, int tentativas, Instant proxima) {
    }

    /** Uma linha do histórico de entregas, para a demo e para o painel da loja. */
    public record Tentativa(Instant quando, String loja, String idEvento, int numero, String resultado) {
    }

    private final Relogio relogio;
    private final LongUnaryOperator sorteioAte;
    private final Map<String, Endpoint> lojas;
    private final Map<String, String> segredos;
    private final List<Entrega> pendentes = new ArrayList<>();
    private final List<Entrega> mortas = new ArrayList<>();
    private final List<Tentativa> historico = new ArrayList<>();

    public FilaDeEntregas(Relogio relogio, LongUnaryOperator sorteioAte, Map<String, Endpoint> lojas, Map<String, String> segredos) {
        this.relogio = relogio;
        this.sorteioAte = sorteioAte;
        this.lojas = lojas;
        this.segredos = segredos;
    }

    public void agendar(String loja, String idEvento, String corpo) {
        pendentes.add(new Entrega(loja, idEvento, corpo, 0, relogio.agora()));
    }

    // <region entrega>
    /** Roda a cada poucos segundos. Cada entrega é independente: uma loja fora do ar não segura as outras. */
    public void rodar() {
        Instant agora = relogio.agora();
        for (Entrega e : List.copyOf(pendentes)) {
            if (e.proxima().isAfter(agora)) continue;
            pendentes.remove(e);
            RespostaHttp r = lojas.get(e.loja()).receber(Assinatura.assinar(segredos.get(e.loja()), e.idEvento(), e.corpo(), agora));
            int numero = e.tentativas() + 1;
            if (r.sucesso() && r.demora().compareTo(LIMITE_DE_ESPERA) <= 0) {
                historico.add(new Tentativa(agora, e.loja(), e.idEvento(), numero, "entregue"));
            } else if (numero >= MAX_TENTATIVAS) {
                mortas.add(new Entrega(e.loja(), e.idEvento(), e.corpo(), numero, agora));
                historico.add(new Tentativa(agora, e.loja(), e.idEvento(), numero, r.status() + " → fila de mortas"));
            } else {
                Instant proxima = agora.plus(espera(numero));
                pendentes.add(new Entrega(e.loja(), e.idEvento(), e.corpo(), numero, proxima));
                historico.add(new Tentativa(agora, e.loja(), e.idEvento(), numero, r.status() + " → de novo às " + HORA.format(proxima)));
            }
        }
    }

    /** Backoff exponencial (30 s, 1 min, 2 min, 4 min, 8 min, até 1 h) com metade da espera sorteada. */
    private Duration espera(int tentativa) {
        long base = Math.min(3600, 30L << (tentativa - 1));
        return Duration.ofSeconds(base / 2 + sorteioAte.applyAsLong(base / 2));
    }
    // </region>

    /** Depois que a loja corrige o endpoint, alguém manda as mortas de novo. */
    public int reprocessarMortas(String loja) {
        List<Entrega> daLoja = mortas.stream().filter(e -> e.loja().equals(loja)).toList();
        mortas.removeAll(daLoja);
        daLoja.forEach(e -> pendentes.add(new Entrega(e.loja(), e.idEvento(), e.corpo(), 0, relogio.agora())));
        return daLoja.size();
    }

    public List<Tentativa> historico() {
        return List.copyOf(historico);
    }

    public List<Entrega> mortas() {
        return List.copyOf(mortas);
    }

    public int pendentes() {
        return pendentes.size();
    }
}
