package softwarearchitecture.architecture.strangler.after;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A figueira em volta da árvore: tudo passa por aqui, e cada rota migra no seu ritmo. */
public final class Fachada implements Sistema {

    // <region route>
    /** Em que ponto da migração está cada rota. Records selados: o switch confere todos os estados. */
    public sealed interface Rota {
        record Legado() implements Rota { }                       // só o legado responde
        record Sombra() implements Rota { }                       // legado responde; o novo roda escondido e é comparado
        record Canario(int percentual) implements Rota { }        // uma fatia do tráfego vai para o novo
        record Novo() implements Rota { }                         // só o novo responde
    }
    // </region>

    private final Sistema legado;
    private final Sistema novo;
    private final Map<String, Rota> rotas = new LinkedHashMap<>();
    private final List<String> diferencas = new ArrayList<>();
    private final Map<String, int[]> saude = new LinkedHashMap<>();    // rota → {chamadas ao novo, erros do novo}
    private int cosmeticas;

    public Fachada(Sistema legado, Sistema novo) {
        this.legado = legado;
        this.novo = novo;
    }

    public void mover(String caminho, Rota rota) {
        rotas.put(caminho, rota);
    }

    public Rota rota(String caminho) {
        return rotas.getOrDefault(caminho, new Rota.Legado());
    }

    // <region facade>
    @Override
    public Resposta atender(Requisicao r) {
        return switch (rota(r.caminho())) {
            case Rota.Legado l -> legado.atender(r);
            case Rota.Sombra s -> {
                Resposta oficial = legado.atender(r);                  // quem responde é sempre o legado
                comparar(r, oficial);                                  // o novo roda em segundo plano, sem risco
                yield oficial;
            }
            case Rota.Canario c -> Math.floorMod(r.id().hashCode(), 100) < c.percentual()
                    ? chamarNovo(r) : legado.atender(r);
            case Rota.Novo n -> novo.atender(r);
        };
    }
    // </region>

    private void comparar(Requisicao r, Resposta oficial) {
        try {
            switch (Comparador.comparar(oficial, novo.atender(r))) {
                case DIFERENTE -> diferencas.add(r.caminho() + " " + r.corpo() + ": legado=" + oficial.corpo() + ", novo diverge");
                case COSMETICA -> cosmeticas++;
                case IGUAL -> { }
            }
        } catch (RuntimeException e) {
            diferencas.add(r.caminho() + " " + r.corpo() + ": o novo lançou erro (" + e.getMessage() + ")");
        }
    }

    private Resposta chamarNovo(Requisicao r) {
        int[] s = saude.computeIfAbsent(r.caminho(), k -> new int[2]);
        s[0]++;
        try {
            return novo.atender(r);
        } catch (RuntimeException e) {
            s[1]++;
            return legado.atender(r);                                  // o usuário não vê o erro: cai para o legado
        }
    }

    /** Se a fatia do novo erra mais que o limite, a rota volta sozinha para o legado. */
    public boolean avaliarCanario(String caminho, double limiteDeErro, int minimoDeAmostras) {
        int[] s = saude.getOrDefault(caminho, new int[2]);
        if (s[0] < minimoDeAmostras || (double) s[1] / s[0] <= limiteDeErro) return false;
        rotas.put(caminho, new Rota.Legado());
        return true;
    }

    public List<String> diferencas() { return List.copyOf(diferencas); }
    public int cosmeticas() { return cosmeticas; }
    public int[] saude(String caminho) { return saude.getOrDefault(caminho, new int[2]); }
    public Map<String, Rota> rotas() { return Map.copyOf(rotas); }
}
