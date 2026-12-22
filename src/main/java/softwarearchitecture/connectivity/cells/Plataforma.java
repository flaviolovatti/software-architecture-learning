package softwarearchitecture.connectivity.cells;

/** O que a simulação pede a cada versão da plataforma. */
public interface Plataforma {

    void receber(Pedido pedido);

    /** Um segundo de trabalho: colher o que terminou e mandar o que cabe aos bancos. */
    void segundo(long agora);
}
