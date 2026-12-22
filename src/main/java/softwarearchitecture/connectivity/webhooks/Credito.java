package softwarearchitecture.connectivity.webhooks;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** O evento que o banco notifica: um crédito recebido na conta de uma loja. */
public record Credito(String id, String conta, long centavos) {

    private static final Pattern CAMPO = Pattern.compile("\"(\\w+)\":\"?([^\",}]*)\"?");

    public String corpo() {
        return "{\"id\":\"" + id + "\",\"conta\":\"" + conta + "\",\"centavos\":" + centavos + "}";
    }

    /** Lê o corpo JSON simples que o banco manda. Num sistema real, um parser de JSON. */
    public static Credito ler(String corpo) {
        Matcher m = CAMPO.matcher(corpo);
        String id = null, conta = null;
        long centavos = 0;
        while (m.find()) {
            switch (m.group(1)) {
                case "id" -> id = m.group(2);
                case "conta" -> conta = m.group(2);
                case "centavos" -> centavos = Long.parseLong(m.group(2));
                default -> { }
            }
        }
        return new Credito(id, conta, centavos);
    }
}
