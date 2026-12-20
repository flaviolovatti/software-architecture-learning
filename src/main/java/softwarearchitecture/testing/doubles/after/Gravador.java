package softwarearchitecture.testing.doubles.after;

import java.util.ArrayList;
import java.util.List;

/** Lista compartilhada onde os dublês anotam cada chamada, na ordem em que acontecem. */
public final class Gravador {
    private final List<String> chamadas = new ArrayList<>();

    public void anotar(String chamada) {
        chamadas.add(chamada);
    }

    public List<String> chamadas() {
        return List.copyOf(chamadas);
    }
}
