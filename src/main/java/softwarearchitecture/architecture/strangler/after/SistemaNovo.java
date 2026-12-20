package softwarearchitecture.architecture.strangler.after;

import java.util.Locale;

/** A reescrita, rota por rota. Chega com dois defeitos que só o tráfego real mostra. */
public final class SistemaNovo implements Sistema {

    private boolean limiteCorrigido;

    /** Corrige o defeito da última mesa, depois que a comparação em sombra o encontrou. */
    public void corrigirLimite() {
        this.limiteCorrigido = true;
    }

    @Override
    public Resposta atender(Requisicao r) {
        return switch (r.caminho()) {
            case "/cardapio" -> new Resposta(200, "pratos=3;prato_do_dia=R$ 32,50");   // outro formato, mesmo valor
            case "/reservas" -> {
                int mesas = Integer.parseInt(r.corpo().replace("mesas=", ""));
                if (mesas < 1) throw new IllegalStateException("reservas: mesas deve ser positivo");   // o legado respondia 400
                boolean cabe = limiteCorrigido ? mesas <= 20 : mesas < 20;                              // defeito: a 20ª mesa
                yield new Resposta(200, cabe ? "ok" : "lotado");
            }
            case "/pedidos" -> {
                int itens = Integer.parseInt(r.corpo().replace("itens=", ""));
                yield new Resposta(200, String.format(Locale.US, "total=%.2f", itens * 28.0));
            }
            default -> new Resposta(404, "nao encontrado");
        };
    }
}
