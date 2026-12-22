package softwarearchitecture.testing.characterization.before;

/**
 * O cálculo de frete do sistema antigo. Ninguém sabe mais por que ele faz o que faz, mas as lojas dependem disso.
 * Tem três comportamentos estranhos que a documentação não menciona.
 */
public final class FreteLegado {

    /** Retorna o frete em centavos. Retorna -1 como sinal de "sem entrega" (peso acima do limite). */
    public long calcular(double peso, String uf, String cupom) {
        if (peso > 30) return -1;                                        // sentinela, não exceção
        long porKg = switch (uf) {
            case "SP" -> 800;
            case "RJ" -> 900;
            case "MG" -> 950;
            default -> 1200;
        };
        long frete = (long) (peso * porKg);                              // trunca o peso × tarifa
        if ("SP".equals(uf) && peso >= 3 && peso < 3.5) frete -= 1000;   // desconto que ninguém pediu, na faixa de 3 kg
        if (cupom != null && cupom.trim().equalsIgnoreCase("frete10")) { // aceita qualquer caixa e espaços
            frete = frete * 90 / 100;
        }
        return frete;
    }
}
