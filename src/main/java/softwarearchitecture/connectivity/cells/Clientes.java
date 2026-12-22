package softwarearchitecture.connectivity.cells;

import java.util.List;

/**
 * Quem pede transferências à plataforma, do ponto de vista dela: as lojas do exemplo 17, ou o gerador de carga do
 * exemplo 19. A plataforma avisa quando conclui ou desiste; quem pede decide o que fazer com isso.
 */
public interface Clientes {

    List<String> nomes();

    void concluido(Pedido p, long agora);

    void falhou(Pedido p, long agora);
}
