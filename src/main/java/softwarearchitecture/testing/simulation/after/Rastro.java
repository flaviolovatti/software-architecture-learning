package softwarearchitecture.testing.simulation.after;

import softwarearchitecture.connectivity.simulator.Relogio;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Tudo o que aconteceu numa execução, com a hora do simulador. A mesma semente dá o mesmo rastro, linha a linha. */
public final class Rastro {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneOffset.UTC);

    private final Relogio relogio;
    private final List<String> linhas = new ArrayList<>();

    Rastro(Relogio relogio) {
        this.relogio = relogio;
    }

    void anotar(String evento) {
        linhas.add(HORA.format(relogio.agora()) + "  " + evento);
    }

    public List<String> linhas() {
        return List.copyOf(linhas);
    }

    /** As linhas que citam esta referência: a história de uma transferência. */
    public List<String> de(String referencia) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(referencia) + "(?!\\d)");
        return linhas.stream().filter(l -> p.matcher(l).find()).toList();
    }

    /** Uma impressão digital do rastro inteiro, para comparar duas execuções da mesma semente. */
    public String impressao() {
        return String.format("%08x", String.join("\n", linhas).hashCode());
    }
}
