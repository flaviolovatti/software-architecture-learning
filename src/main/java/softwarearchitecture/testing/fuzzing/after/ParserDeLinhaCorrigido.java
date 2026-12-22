package softwarearchitecture.testing.fuzzing.after;

import softwarearchitecture.testing.fuzzing.before.ParserDeLinha;

/**
 * A correção: cada índice é checado antes de ser usado, e a linha inválida vira uma exceção conhecida.
 * O fuzzer continua valendo como teste: a ausência de falhas só vale para o que ele explorou.
 */
public final class ParserDeLinhaCorrigido {

    public ParserDeLinha.Lancamento parse(String linha) {
        Cobertura.marca("inicio");
        if (linha == null || linha.length() < 22) {
            Cobertura.marca("curta");
            throw new IllegalArgumentException("linha curta");
        }
        if (linha.charAt(0) != 'T') {
            Cobertura.marca("tipo-errado");
            throw new IllegalArgumentException("tipo de registro");
        }
        String valor = linha.substring(4, 14);
        if (!valor.matches("\\d+")) {
            Cobertura.marca("valor-invalido");
            throw new IllegalArgumentException("valor não numérico");
        }
        String texto = linha.substring(22);
        int barra = texto.indexOf('|');
        if (barra >= 0) {
            Cobertura.marca("parcela");
            if (barra + 3 >= texto.length()) {
                Cobertura.marca("parcela-incompleta");
                throw new IllegalArgumentException("parcela incompleta");
            }
            char atual = texto.charAt(barra + 1);
            char total = texto.charAt(barra + 3);
            Cobertura.marca(atual == total ? "parcela-final" : "parcela-em-andamento");
        }
        Cobertura.marca("ok");
        return new ParserDeLinha.Lancamento(linha.substring(1, 4), Long.parseLong(valor), linha.substring(14, 22), texto);
    }
}
