package softwarearchitecture.connectivity.cells.after;

import softwarearchitecture.connectivity.cells.Chamadas;
import softwarearchitecture.connectivity.cells.Clientes;
import softwarearchitecture.connectivity.cells.Pedido;
import softwarearchitecture.connectivity.cells.Plataforma;
import softwarearchitecture.connectivity.cells.Tentativa;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Depois: as 40 lojas divididas em 4 células de 10. Os mesmos 260 trabalhadores, agora 65 por célula e, dentro dela,
 * separados por banco. Um roteador fino na frente só sabe uma coisa: em que célula está cada loja.
 */
public final class PlataformaEmCelulas implements Plataforma {

    private final SimuladorDeBancos sim;
    private final List<Celula> celulas = new ArrayList<>();

    // <region roteador>
    private final Map<String, Celula> celulaDaLoja = new LinkedHashMap<>();   // tabela fixa, decidida no cadastro

    public PlataformaEmCelulas(SimuladorDeBancos sim, Clientes lojas, int quantas) {
        this.sim = sim;
        for (int i = 0; i < quantas; i++) {
            celulas.add(new Celula(i, quantas, sim, lojas));
        }
        List<String> nomes = lojas.nomes();
        for (int i = 0; i < nomes.size(); i++) {
            celulaDaLoja.put(nomes.get(i), celulas.get(i % quantas));
        }
    }

    @Override
    public void receber(Pedido pedido) {
        celulaDaLoja.get(pedido.loja()).receber(pedido);
    }

    @Override
    public void segundo(long agora) {
        celulas.forEach(c -> c.colher(agora));
        Map<String, List<Tentativa>> chamadas = new LinkedHashMap<>();
        celulas.forEach(c -> c.escolher(agora, chamadas));
        Chamadas.enviar(sim, chamadas, agora);          // as células só se encontram aqui: no banco
    }
    // </region>

    public List<Celula> celulas() {
        return List.copyOf(celulas);
    }

    public Celula celulaDa(String loja) {
        return celulaDaLoja.get(loja);
    }
}
