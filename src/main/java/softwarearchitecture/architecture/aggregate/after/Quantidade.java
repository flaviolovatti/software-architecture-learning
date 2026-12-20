package softwarearchitecture.architecture.aggregate.after;

/** Objeto de valor: nasce válido, é imutável e compara por valor. */
public record Quantidade(int valor) {
    public Quantidade {
        if (valor < 1 || valor > 4) throw new IllegalArgumentException("de 1 a 4 ingressos por compra");
    }
}
