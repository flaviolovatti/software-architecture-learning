package softwarearchitecture.testing.characterization.after;

/** Uma entrada do cálculo: o peso em quilos, a UF de destino e o cupom (pode ser nulo). */
public record Entrada(double peso, String uf, String cupom) {
}
