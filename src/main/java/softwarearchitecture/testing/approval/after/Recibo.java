package softwarearchitecture.testing.approval.after;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

/**
 * O recibo com as dependências injetadas: o relógio e o gerador de id entram de fora.
 * Em produção, entram os reais. No teste, entram valores fixos, e a saída passa a ser reproduzível.
 */
public final class Recibo {

    private final Clock relogio;
    private final Supplier<String> ids;

    public Recibo(Clock relogio, Supplier<String> ids) {
        this.relogio = relogio;
        this.ids = ids;
    }

    public String render(String cliente, long totalCentavos) {
        String data = LocalDateTime.now(relogio).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        return "RECIBO " + ids.get() + "\n"
                + "Data: " + data + "\n"
                + "Cliente: " + cliente + "\n"
                + "Total: " + String.format(java.util.Locale.forLanguageTag("pt-BR"), "R$ %,.2f", totalCentavos / 100.0) + "\n";
    }
}
