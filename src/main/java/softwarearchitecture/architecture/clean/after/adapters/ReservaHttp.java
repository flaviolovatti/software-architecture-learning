package softwarearchitecture.architecture.clean.after.adapters;

import softwarearchitecture.architecture.clean.after.domain.RegraViolada;
import softwarearchitecture.architecture.clean.after.usecase.ReservarSala;

import java.time.LocalDateTime;

// <region adapter>
/** Adaptador de entrada: traduz o formato HTTP para o pedido do caso de uso, e o resultado para um status. */
public final class ReservaHttp {

    private final ReservarSala reservarSala;

    public ReservaHttp(ReservarSala reservarSala) {
        this.reservarSala = reservarSala;
    }

    public String post(String corpo) {
        ReservarSala.Pedido pedido;
        try {
            pedido = ler(corpo);
        } catch (RuntimeException e) {
            return "400 corpo inválido";
        }
        try {
            reservarSala.executar(pedido);
            return "201 reservada";
        } catch (ReservarSala.SalaOcupada e) {
            return "409 sala ocupada";
        } catch (RegraViolada e) {
            return "422 " + e.getMessage();
        }
    }

    private static ReservarSala.Pedido ler(String corpo) {
        String sala = null, pessoa = null;
        LocalDateTime inicio = null;
        int min = 0;
        for (String par : corpo.split(";")) {
            String[] kv = par.split("=");
            switch (kv[0]) {
                case "sala" -> sala = kv[1];
                case "pessoa" -> pessoa = kv[1];
                case "inicio" -> inicio = LocalDateTime.parse(kv[1]);
                case "min" -> min = Integer.parseInt(kv[1]);
                default -> { }
            }
        }
        if (sala == null || pessoa == null || inicio == null || min == 0) throw new IllegalArgumentException();
        return new ReservarSala.Pedido(sala, pessoa, inicio, min);
    }
}
// </region>
