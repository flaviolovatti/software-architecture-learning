package softwarearchitecture.connectivity.cells;

import softwarearchitecture.connectivity.simulator.ApiSobCarga;

/** Um pedido dentro da plataforma: quantas vezes já foi repetido, e o que aconteceu na última chamada. */
public final class Tentativa {

    private final Pedido pedido;
    private int repeticoes;
    private long terminaEm;
    private long liberadaEm;
    private boolean atendida;
    private boolean erroNosso;

    public Tentativa(Pedido pedido) {
        this.pedido = pedido;
    }

    public Pedido pedido() {
        return pedido;
    }

    public String banco() {
        return pedido.banco();
    }

    public int repeticoes() {
        return repeticoes;
    }

    public long terminaEm() {
        return terminaEm;
    }

    public long liberadaEm() {
        return liberadaEm;
    }

    public boolean atendida() {
        return atendida;
    }

    public boolean erroNosso() {
        return erroNosso;
    }

    /** O banco respondeu em 1 s, ou não respondeu e o trabalhador esperou o tempo-limite inteiro. */
    void respondida(boolean atendida, long agora) {
        this.atendida = atendida;
        this.erroNosso = false;
        this.terminaEm = agora + (atendida ? 1 : ApiSobCarga.TEMPO_LIMITE.toSeconds());
    }

    /** O conector recusou antes de chamar o banco: erro nosso, em 1 s. */
    public void recusadaAqui(long agora) {
        this.atendida = false;
        this.erroNosso = true;
        this.terminaEm = agora + 1;
    }

    /** Mais uma tentativa, que só pode sair a partir de {@code liberadaEm}. */
    public void repetir(long liberadaEm) {
        this.repeticoes++;
        this.liberadaEm = liberadaEm;
    }
}
