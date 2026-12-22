package softwarearchitecture.connectivity.cells;

import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** O segundo do lado dos bancos: todas as chamadas da plataforma a cada banco, de todas as células juntas. */
public final class Chamadas {

    public static final List<String> BANCOS = List.of("Aurora", "Boreal", "Cerrado");

    private Chamadas() {
    }

    /** Cada banco atende o que consegue, sorteado entre as chamadas do segundo; as outras esperam o tempo-limite. */
    public static void enviar(SimuladorDeBancos sim, Map<String, List<Tentativa>> porBanco, long agora) {
        for (String banco : BANCOS) {
            List<Tentativa> chamadas = porBanco.getOrDefault(banco, List.of());
            int atendidas = sim.sobCarga(banco).atender(chamadas.size());
            Set<Tentativa> sorteadas = Collections.newSetFromMap(new IdentityHashMap<>());
            sorteadas.addAll(atendidas == chamadas.size() ? chamadas : sim.emOrdemDeChegada(chamadas).subList(0, atendidas));
            for (Tentativa t : chamadas) {
                t.respondida(sorteadas.contains(t), agora);
            }
        }
    }
}
