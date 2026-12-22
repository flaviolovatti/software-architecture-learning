package softwarearchitecture.architecture.parallelrun.after;

/** A comparação de um vendedor: o que o legado pagaria contra o que o motor novo calculou. */
public record Resultado(String vendedor, long legado, long novo) {

    public long diferenca() {
        return Math.abs(legado - novo);
    }
}
