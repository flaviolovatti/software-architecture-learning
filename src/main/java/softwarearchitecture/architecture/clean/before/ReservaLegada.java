package softwarearchitecture.architecture.clean.before;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reserva de salas, versão "tudo num lugar": HTTP, regra de negócio, armazenamento e e-mail na mesma classe.
 */
public class ReservaLegada {

    private final List<String[]> tabela = new ArrayList<>();      // simula a tabela "reservas" de um banco
    public final List<String> emailsEnviados = new ArrayList<>();  // simula o servidor de e-mail

    // <region before>
    public String post(String corpo) {
        // 1. HTTP: "sala=A;pessoa=Ana;inicio=2026-03-10T09:00;min=60"
        String sala = null, pessoa = null;
        LocalDateTime inicio = null;
        int min = 0;
        try {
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
        } catch (RuntimeException e) {
            return "400 corpo inválido";
        }
        // 2. regra de negócio, misturada com o formato da resposta
        if (min < 15 || min > 240) return "422 duração deve ficar entre 15 e 240 minutos";
        if (inicio.getHour() < 8 || inicio.plusMinutes(min).isAfter(inicio.toLocalDate().atTime(18, 0)))
            return "422 fora do horário comercial (8h às 18h)";
        // 3. "SQL": lê tudo da sala e compara na mão
        for (String[] linha : tabela) {
            if (linha[0].equals(sala)) {
                LocalDateTime ini2 = LocalDateTime.parse(linha[2]);
                LocalDateTime fim2 = ini2.plusMinutes(Long.parseLong(linha[3]));
                if (inicio.isBefore(fim2) && ini2.isBefore(inicio.plusMinutes(min))) return "409 sala ocupada";
            }
        }
        tabela.add(new String[]{sala, pessoa, inicio.toString(), String.valueOf(min)});
        // 4. e-mail enviado dentro da mesma função
        emailsEnviados.add("para " + pessoa + ": sala " + sala + " reservada às " + inicio.toLocalTime());
        return "201 reservada";
    }
    // </region>
}
