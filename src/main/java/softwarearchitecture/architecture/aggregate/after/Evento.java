package softwarearchitecture.architecture.aggregate.after;

import java.util.ArrayList;
import java.util.List;

// <region aggregate>
/**
 * Raiz do agregado. Guarda a regra "nunca vender mais do que a capacidade" e é o único caminho
 * para mudar o número de vendidos: não existe setVendidos().
 */
public final class Evento {

    private final String id;
    private final int capacidade;
    private int vendidos;
    private final int versaoLida;                                   // para a checagem otimista no repositório
    private final List<EventoDeDominio> pendentes = new ArrayList<>();

    private Evento(String id, int capacidade, int vendidos, int versaoLida) {
        this.id = id;
        this.capacidade = capacidade;
        this.vendidos = vendidos;
        this.versaoLida = versaoLida;
    }

    public static Evento novo(String id, int capacidade, int vendidos) {
        return new Evento(id, capacidade, vendidos, 0);
    }

    public void comprar(Quantidade quantidade, String comprador) {
        if (vendidos + quantidade.valor() > capacidade)
            throw new IllegalStateException("só restam " + (capacidade - vendidos) + " ingresso(s)");
        vendidos += quantidade.valor();
        pendentes.add(new EventoDeDominio.IngressosVendidos(id, comprador, quantidade.valor()));
        if (vendidos == capacidade) pendentes.add(new EventoDeDominio.EventoEsgotado(id));
    }

    public String id() { return id; }
    public int vendidos() { return vendidos; }
    public int capacidade() { return capacidade; }
    int versaoLida() { return versaoLida; }

    /** Entrega os fatos acumulados e esvazia a lista; quem chama publica depois de gravar. */
    List<EventoDeDominio> retirarEventos() {
        List<EventoDeDominio> copia = List.copyOf(pendentes);
        pendentes.clear();
        return copia;
    }

    Evento reconstituir(int versao) {
        return new Evento(id, capacidade, vendidos, versao);
    }
}
// </region>
