package softwarearchitecture.testing.load.before;

import softwarearchitecture.connectivity.cells.Pedido;
import softwarearchitecture.testing.load.Gerador;
import softwarearchitecture.testing.load.Medidas;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Antes: o teste de carga mais comum. Um número fixo de usuários virtuais, cada um querendo um pedido a cada 2 s
 * (o tempo de ida e volta de um pedido atendido, neste modelo), e cada um esperando a resposta do anterior para
 * mandar o próximo (o modelo fechado). Metade começa no segundo 0 e metade no segundo 1. A latência é medida do envio
 * até a resposta. Ninguém repete nada: se demorou 30 s, o usuário desiste e segue.
 */
public final class UsuariosVirtuais implements Gerador {

    private static final int INTERVALO = 2;

    private static final class Usuario {
        final String loja;
        final String banco;
        long previsto;                 // quando ele queria mandar o próximo pedido
        Pedido emVoo;
        final long fase;

        Usuario(String loja, String banco, long previsto) {
            this.loja = loja;
            this.banco = banco;
            this.previsto = previsto;
            this.fase = previsto;
        }
    }

    private final List<Usuario> usuarios = new ArrayList<>();
    private final Map<Long, Usuario> donoDoPedido = new HashMap<>();
    private final Map<Long, Long> previstoDoPedido = new HashMap<>();
    private final Medidas doEnvio;
    private final Medidas doPrevisto;
    private final List<String> nomes;
    private long proximoId;
    private int previstos;

    /** Quantos usuários para cada banco, distribuídos entre as 40 lojas. Passe um mapa com ordem definida. */
    public UsuariosVirtuais(int segundos, List<String> nomes, Map<String, Integer> porBanco) {
        this.nomes = List.copyOf(nomes);
        this.doEnvio = new Medidas(segundos);
        this.doPrevisto = new Medidas(segundos);
        int i = 0;
        for (var e : porBanco.entrySet()) {
            for (int k = 0; k < e.getValue(); k++) {
                usuarios.add(new Usuario(nomes.get(i % nomes.size()), e.getKey(), i++ % INTERVALO));
            }
        }
    }

    // <region before>
    @Override
    public List<Pedido> chegando(long agora) {
        List<Pedido> novos = new ArrayList<>();
        for (Usuario u : usuarios) {
            if (agora % INTERVALO == u.fase) {
                previstos++;                                   // o que o teste queria mandar neste segundo
            }
            if (u.emVoo != null || u.previsto > agora) {
                continue;                                      // esperando a resposta: este pedido não sai
            }
            u.emVoo = new Pedido(proximoId++, u.loja, u.banco, agora, false);
            donoDoPedido.put(u.emVoo.id(), u);
            previstoDoPedido.put(u.emVoo.id(), u.previsto);
            u.previsto += INTERVALO;
            novos.add(u.emVoo);
            doEnvio.enviado(agora);
        }
        return novos;
    }

    @Override
    public void concluido(Pedido p, long agora) {
        Usuario u = donoDoPedido.remove(p.id());
        if (u == null) {
            return;                                            // já tinha desistido
        }
        u.emVoo = null;
        doEnvio.concluido(agora, (int) (agora - p.chegouEm()));                     // o que o relatório mostra
        doPrevisto.concluido(agora, (int) (agora - previstoDoPedido.get(p.id())));  // o que o usuário sentiu
    }
    // </region>

    @Override
    public void falhou(Pedido p, long agora) {
        Usuario u = donoDoPedido.remove(p.id());
        if (u != null) {
            u.emVoo = null;
            doEnvio.perdido(agora);
        }
    }

    @Override
    public void vencer(long agora) {
        for (Usuario u : usuarios) {
            if (u.emVoo != null && u.emVoo.prazo() <= agora) {
                donoDoPedido.remove(u.emVoo.id());
                u.emVoo = null;
                doEnvio.perdido(agora);
            }
        }
    }

    @Override
    public List<String> nomes() {
        return nomes;
    }

    @Override
    public Medidas medidas() {
        return doEnvio;
    }

    /** As mesmas conclusões, com a latência contada a partir de quando o usuário queria mandar. */
    public Medidas medidasDoPrevisto() {
        return doPrevisto;
    }

    public int previstos() {
        return previstos;
    }
}
