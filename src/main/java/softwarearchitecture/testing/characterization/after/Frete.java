package softwarearchitecture.testing.characterization.after;

import java.util.Optional;

/** A reescrita limpa: regras nomeadas, sem sentinela e sem desconto escondido. Esta versão muda o comportamento. */
public final class Frete {

    public Optional<Long> calcular(Entrada e) {
        if (e.peso() > 30) return Optional.empty();
        long porKg = tarifaPorKg(e.uf());
        long frete = Math.round(e.peso() * porKg);
        if (e.cupom() != null && e.cupom().equals("FRETE10")) {
            frete = Math.round(frete * 0.9);
        }
        return Optional.of(frete);
    }

    private static long tarifaPorKg(String uf) {
        return switch (uf) {
            case "SP" -> 800;
            case "RJ" -> 900;
            case "MG" -> 950;
            default -> 1200;
        };
    }
}
