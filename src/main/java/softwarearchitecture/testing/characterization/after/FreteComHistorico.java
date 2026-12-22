package softwarearchitecture.testing.characterization.after;

import java.util.Optional;

/**
 * A reescrita que preserva o comportamento antigo, com cada comportamento estranho dado um nome.
 * Chega ao mesmo resultado do legado, e o nome deixa explícito o que antes estava escondido.
 */
public final class FreteComHistorico {

    public Optional<Long> calcular(Entrada e) {
        if (e.peso() > 30) return Optional.empty();              // o legado retornava -1 aqui; o chamador converte
        long porKg = tarifaPorKg(e.uf());
        long frete = (long) (e.peso() * porKg);                  // o legado trunca, não arredonda
        frete = descontoNaFaixaDeTresQuilos(e, frete);
        frete = cupomAceitaQualquerCaixa(e.cupom(), frete);
        return Optional.of(frete);
    }

    /** Herdado: SP entre 3 e 3,5 kg ganha R$ 10,00 de desconto. Nenhum produto pediu isso. */
    private static long descontoNaFaixaDeTresQuilos(Entrada e, long frete) {
        boolean sp = "SP".equals(e.uf());
        return sp && e.peso() >= 3 && e.peso() < 3.5 ? frete - 1000 : frete;
    }

    /** Herdado: o cupom ignora caixa e espaços. A versão limpa exige o texto exato. */
    private static long cupomAceitaQualquerCaixa(String cupom, long frete) {
        return cupom != null && cupom.trim().equalsIgnoreCase("frete10") ? frete * 90 / 100 : frete;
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
