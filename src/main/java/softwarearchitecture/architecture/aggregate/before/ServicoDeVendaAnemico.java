package softwarearchitecture.architecture.aggregate.before;

import java.util.HashMap;
import java.util.Map;

/** Serviço com toda a regra, sobre um modelo anêmico, com leitura e gravação em "transações" separadas. */
public class ServicoDeVendaAnemico {

    private final Map<String, EventoAnemico> tabela = new HashMap<>();   // cada leitura devolve uma cópia, como um banco

    public void cadastrar(EventoAnemico e) {
        tabela.put(e.getId(), e.copia());
    }

    public EventoAnemico ler(String id) {
        return tabela.get(id).copia();
    }

    // <region before>
    /** @param entreLeituraEGravacao simula outra requisição que chega entre a nossa leitura e a nossa gravação */
    public void comprar(String eventoId, int quantidade, Runnable entreLeituraEGravacao) {
        EventoAnemico evento = ler(eventoId);                                   // 1. lê
        if (quantidade < 1 || quantidade > 4) throw new IllegalArgumentException("de 1 a 4 ingressos por compra");
        if (evento.getVendidos() + quantidade > evento.getCapacidade())         // 2. confere a regra
            throw new IllegalStateException("esgotado");
        entreLeituraEGravacao.run();                                            // (outra pessoa compra aqui)
        evento.setVendidos(evento.getVendidos() + quantidade);                  // 3. grava por cima
        tabela.put(eventoId, evento);
    }
    // </region>
}
