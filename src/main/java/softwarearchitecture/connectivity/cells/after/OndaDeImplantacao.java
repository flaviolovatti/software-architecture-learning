package softwarearchitecture.connectivity.cells.after;

import softwarearchitecture.connectivity.cells.Versao;

import java.util.ArrayList;
import java.util.List;

/**
 * Uma versão nova vai para uma célula de cada vez. A cada 30 s, um portão olha a célula que acabou de receber:
 * com mais de 5% de erros nossos, a versão volta em todas as células que já a receberam e a onda para.
 * Se a célula passa 10 minutos limpa, a próxima recebe.
 */
public final class OndaDeImplantacao {

    private static final long OBSERVAR_POR = 600;
    private static final long PORTAO_A_CADA = 30;
    private static final int MINIMO = 20;

    private final List<Celula> ordem;
    private final List<String> eventos = new ArrayList<>();
    private Versao nova;
    private int atual = -1;
    private long desde;
    private boolean encerrada;

    public OndaDeImplantacao(List<Celula> ordem) {
        this.ordem = List.copyOf(ordem);
    }

    // <region onda>
    public void iniciar(Versao versao, long agora) {
        nova = versao;
        atual = 0;
        desde = agora;
        ordem.get(0).implantar(versao);
        eventos.add("segundo " + agora + ": " + versao + " na célula " + ordem.get(0).numero());
    }

    public void segundo(long agora) {
        if (atual < 0 || encerrada || (agora - desde) % PORTAO_A_CADA != 0 || agora == desde) {
            return;
        }
        Celula c = ordem.get(atual);
        int tentativas = c.tentativasRecentes(agora);
        if (tentativas >= MINIMO && c.errosNossosRecentes(agora) * 20 > tentativas) {
            for (int i = 0; i <= atual; i++) {
                ordem.get(i).implantar(Versao.V1);
            }
            encerrada = true;
            eventos.add("segundo " + agora + ": portão da célula " + c.numero() + " vê " + c.errosNossosRecentes(agora)
                    + " erros nossos em " + tentativas + " tentativas → " + nova + " revertida, onda parada");
        } else if (agora - desde >= OBSERVAR_POR) {
            if (++atual == ordem.size()) {
                encerrada = true;
                eventos.add("segundo " + agora + ": " + nova + " em todas as células");
                return;
            }
            desde = agora;
            ordem.get(atual).implantar(nova);
            eventos.add("segundo " + agora + ": " + nova + " na célula " + ordem.get(atual).numero());
        }
    }
    // </region>

    public List<String> eventos() {
        return List.copyOf(eventos);
    }
}
