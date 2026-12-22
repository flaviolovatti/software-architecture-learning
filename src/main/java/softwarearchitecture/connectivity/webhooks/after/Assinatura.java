package softwarearchitecture.connectivity.webhooks.after;

import softwarearchitecture.connectivity.simulator.RequisicaoHttp;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/**
 * Assinatura HMAC-SHA256 sobre {@code timestamp + "." + corpo}, no cabeçalho {@code X-Assinatura: t=...,v1=...}.
 * A mesma regra serve para verificar o que o banco manda e para assinar o que a plataforma manda às lojas.
 */
public final class Assinatura {

    public static final Duration TOLERANCIA = Duration.ofMinutes(5);

    private final List<String> segredos;

    /** O segredo atual e, durante uma rotação, também o anterior. */
    public Assinatura(List<String> segredos) {
        this.segredos = List.copyOf(segredos);
    }

    // <region assinatura>
    public boolean valida(RequisicaoHttp r, Instant agora) {
        Map<String, String> partes = partes(r.cabecalho("X-Assinatura"));
        long t;
        byte[] recebida;
        try {
            t = Long.parseLong(partes.get("t"));
            recebida = HexFormat.of().parseHex(partes.get("v1"));
        } catch (RuntimeException e) {
            return false;                                       // cabeçalho ausente ou malformado
        }
        if (Math.abs(agora.getEpochSecond() - t) > TOLERANCIA.toSeconds()) {
            return false;                                       // fora da janela: pode ser uma requisição antiga reenviada
        }
        for (String segredo : segredos) {
            byte[] esperada = hmac(segredo, t + "." + r.corpo());
            if (MessageDigest.isEqual(esperada, recebida)) {    // comparação em tempo constante
                return true;
            }
        }
        return false;
    }
    // </region>

    /** Assina uma requisição para uma loja, com o segredo daquela loja. */
    public static RequisicaoHttp assinar(String segredo, String idEvento, String corpo, Instant agora) {
        long t = agora.getEpochSecond();
        String v1 = HexFormat.of().formatHex(hmac(segredo, t + "." + corpo));
        return new RequisicaoHttp(Map.of("X-Evento", idEvento, "X-Assinatura", "t=" + t + ",v1=" + v1), corpo);
    }

    private static Map<String, String> partes(String cabecalho) {
        Map<String, String> partes = new HashMap<>();
        if (cabecalho != null) {
            for (String parte : cabecalho.split(",")) {
                String[] kv = parte.split("=", 2);
                if (kv.length == 2) partes.put(kv[0].strip(), kv[1].strip());
            }
        }
        return partes;
    }

    private static byte[] hmac(String segredo, String mensagem) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(mensagem.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
