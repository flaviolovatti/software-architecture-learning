package softwarearchitecture.architecture.strangler.after;

/** O sistema antigo do restaurante: funciona, tem as suas manias e é a referência do comportamento. */
public final class SistemaLegado implements Sistema {

    @Override
    public Resposta atender(Requisicao r) {
        return switch (r.caminho()) {
            case "/cardapio" -> new Resposta(200, "pratos=3;prato_do_dia=32.50");
            case "/reservas" -> {
                int mesas = Integer.parseInt(r.corpo().replace("mesas=", ""));
                if (mesas < 1) yield new Resposta(400, "invalido");
                yield new Resposta(200, mesas <= 20 ? "ok" : "lotado");
            }
            case "/pedidos" -> {
                int itens = Integer.parseInt(r.corpo().replace("itens=", ""));
                yield new Resposta(200, String.format(java.util.Locale.US, "total=%.2f", itens * 28.0));
            }
            default -> new Resposta(404, "nao encontrado");
        };
    }
}
