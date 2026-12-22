package softwarearchitecture.testing.approval.before;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/** Antes: o recibo lê o relógio e gera um id aleatório. Qualquer teste que compare o texto falha na execução seguinte. */
public final class ReciboComRelogio {

    public String render(String cliente, long totalCentavos) {
        String id = UUID.randomUUID().toString();
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        return "RECIBO " + id + "\nData: " + data + "\nCliente: " + cliente + "\nTotal: " + totalCentavos + "\n";
    }
}
