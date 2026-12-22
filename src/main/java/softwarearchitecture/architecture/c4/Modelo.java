package softwarearchitecture.architecture.c4;

import java.util.List;

/**
 * O modelo C4 declarado: contêineres (pacotes) e relações entre eles. Cada relação diz como os contêineres conversam.
 * SINCRONA: a origem chama o destino. EVENTO: a origem publica e não conhece o destino.
 */
public final class Modelo {

    public enum Tipo { SINCRONA, EVENTO }

    public record Conteiner(String nome, String pacote) {
    }

    public record Relacao(String origem, String destino, Tipo tipo) {
    }

    private Modelo() {
    }

    public static final List<Conteiner> CONTEINERS = List.of(
            new Conteiner("Pedidos", "pedidos"),
            new Conteiner("Pagamentos", "pagamentos"),
            new Conteiner("Contabilidade", "contabilidade"));

    /** O que o time decidiu: pedidos chama pagamentos de forma síncrona, e contabilidade reage a um evento de pedidos. */
    public static final List<Relacao> RELACOES = List.of(
            new Relacao("Pedidos", "Pagamentos", Tipo.SINCRONA),
            new Relacao("Pedidos", "Contabilidade", Tipo.EVENTO));
}
