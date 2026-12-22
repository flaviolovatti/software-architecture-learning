package softwarearchitecture.testing.load;

import softwarearchitecture.connectivity.cells.Clientes;
import softwarearchitecture.connectivity.cells.Pedido;

import java.util.List;

/** Um gerador de carga: decide quem pede em cada segundo, e o que faz quando a plataforma responde ou demora. */
public interface Gerador extends Clientes {

    List<Pedido> chegando(long agora);

    /** O cliente desiste do que passou do prazo. */
    void vencer(long agora);

    Medidas medidas();
}
