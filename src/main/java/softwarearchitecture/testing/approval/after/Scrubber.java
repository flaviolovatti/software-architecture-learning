package softwarearchitecture.testing.approval.after;

/**
 * Troca o que é diferente em cada execução por um marcador fixo: data e identificador.
 * O restante do texto continua exatamente como foi gerado, e é ele que a aprovação compara.
 */
public final class Scrubber {

    private Scrubber() {
    }

    public static String limpar(String texto) {
        return texto
                .replaceAll("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}", "<DATA>")
                .replaceAll("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}", "<ID>");
    }
}
