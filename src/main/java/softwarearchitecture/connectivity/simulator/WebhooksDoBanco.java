package softwarearchitecture.connectivity.simulator;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Map;

/**
 * Notificações que um banco manda para a plataforma, como a maioria dos bancos e provedores faz:
 * pelo menos uma vez, assinadas com HMAC-SHA256 sobre {@code timestamp + "." + corpo}.
 *
 * O banco espera até 5 s por uma resposta 2xx. Sem ela, espera 1 minuto e manda de novo, até 4 vezes.
 * Mesmo quando recebe 2xx, às vezes manda a mesma notificação outra vez (a chance é sorteada pela semente).
 */
public final class WebhooksDoBanco {

    public static final Duration LIMITE_DE_ESPERA = Duration.ofSeconds(5);
    public static final int TENTATIVAS = 4;

    private final SimuladorDeBancos sim;
    private final String segredo;
    private double chanceDeDuplicar;

    WebhooksDoBanco(SimuladorDeBancos sim, String segredo) {
        this.sim = sim;
        this.segredo = segredo;
    }

    public void sortearDuplicacoes(double chance) {
        this.chanceDeDuplicar = chance;
    }

    /** Monta a requisição como o banco monta: o timestamp é o da hora do envio, e a assinatura cobre os dois. */
    public RequisicaoHttp assinar(String idEvento, String corpo) {
        long t = sim.relogio().agora().getEpochSecond();
        String v1 = hmacHex(segredo, t + "." + corpo);
        return new RequisicaoHttp(Map.of("X-Evento", idEvento, "X-Assinatura", "t=" + t + ",v1=" + v1), corpo);
    }

    /** Entrega a notificação ao endpoint e devolve quantas requisições mandou. */
    public int entregar(String idEvento, String corpo, Endpoint endpoint) {
        int enviadas = 0;
        for (int i = 1; i <= TENTATIVAS; i++) {
            RespostaHttp r = endpoint.receber(assinar(idEvento, corpo));
            enviadas++;
            boolean esgotou = r.demora().compareTo(LIMITE_DE_ESPERA) > 0;
            sim.relogio().avancar(esgotou ? LIMITE_DE_ESPERA : r.demora());
            if (!esgotou && r.sucesso()) {
                if (sim.sortear(chanceDeDuplicar)) {
                    endpoint.receber(assinar(idEvento, corpo));      // a mesma notificação, de novo
                    enviadas++;
                }
                return enviadas;
            }
            sim.relogio().avancar(Duration.ofMinutes(1));
        }
        return enviadas;
    }

    /** HMAC-SHA256 em hexadecimal: o mesmo cálculo que o banco documenta para quem recebe. */
    public static String hmacHex(String segredo, String mensagem) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(mensagem.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
