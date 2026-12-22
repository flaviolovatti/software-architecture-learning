package softwarearchitecture.testing.fuzzing.before;

import softwarearchitecture.testing.fuzzing.after.Cobertura;

/**
 * O parser de linhas de arquivo de retorno, na versão que foi para produção.
 * Formato: T + código (3) + valor (10 dígitos) + data (8) + texto livre.
 * Bug: quando o texto tem '|' (indicador de parcela), ele lê dois caracteres depois da barra sem checar o tamanho.
 */
public final class ParserDeLinha {

    public record Lancamento(String codigo, long centavos, String data, String texto) {
    }

    public Lancamento parse(String linha) {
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
        if (texto.indexOf('|') >= 0) {
            Cobertura.marca("parcela");
            int barra = texto.indexOf('|');
            char atual = texto.charAt(barra + 1);        // BUG: sem checar o tamanho
            char total = texto.charAt(barra + 3);        // BUG: '|1' no fim do texto estoura aqui
            Cobertura.marca(atual == total ? "parcela-final" : "parcela-em-andamento");
        }
        Cobertura.marca("ok");
        return new Lancamento(linha.substring(1, 4), Long.parseLong(valor), linha.substring(14, 22), texto);
    }
}
