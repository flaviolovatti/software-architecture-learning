package softwarearchitecture.architecture.events;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Um broker em memória, com o tempo em segundos e sem threads. Cada assinante recebe a sua cópia de cada mensagem,
 * entre 1 e 4 segundos depois da publicação quando a rede atrasa, e por isso duas mensagens podem chegar fora de
 * ordem. Um serviço fora do ar não perde nada: as mensagens esperam por ele e chegam quando ele volta. Cada consumidor
 * recebe cada mensagem uma vez; a deduplicação já foi assunto do exemplo 13.
 */
public final class Broker {

    /** Quem ouve o quê: o mapa de acoplamento do sistema. */
    public record Assinatura(String servico, String mensagem) {
    }

    private record Envelope(long quando, long seq, String servico, Consumer<Mensagem> acao, Mensagem mensagem) {
    }

    private record Assinante(String servico, Consumer<Mensagem> acao) {
    }

    private final Random random;
    private final boolean atrasa;
    private final PriorityQueue<Envelope> fila =
            new PriorityQueue<>(Comparator.comparingLong(Envelope::quando).thenComparingLong(Envelope::seq));
    private final Map<String, List<Assinante>> assinantes = new LinkedHashMap<>();
    private final List<Assinatura> assinaturas = new ArrayList<>();
    private final Map<String, Set<String>> emissores = new LinkedHashMap<>();
    private final Map<String, long[]> quedas = new HashMap<>();
    private final Map<Long, List<String>> rastro = new HashMap<>();
    private long agora;
    private long seq;
    private long ids;

    public Broker(Random random, boolean atrasa) {
        this.random = random;
        this.atrasa = atrasa;
    }

    public void assinar(String servico, String mensagem, Consumer<Mensagem> acao) {
        assinantes.computeIfAbsent(mensagem, k -> new ArrayList<>()).add(new Assinante(servico, acao));
        assinaturas.add(new Assinatura(servico, mensagem));
    }

    public void publicar(String de, String nome, Pedido pedido, String motivo) {
        emissores.computeIfAbsent(nome, k -> new LinkedHashSet<>()).add(de);
        Mensagem m = new Mensagem(++ids, nome, de, pedido, motivo);
        anotar(pedido.id(), de + " publica " + nome + (motivo == null ? "" : " (" + motivo + ")"));
        for (Assinante a : assinantes.getOrDefault(nome, List.of())) {
            long atraso = 1 + (atrasa ? random.nextInt(4) : 0);
            fila.add(new Envelope(agora + atraso, seq++, a.servico(), a.acao(), m));
        }
    }

    /** O serviço não consome nada entre {@code de} e {@code ate}; o que chegar para ele espera. */
    public void foraDoAr(String servico, long de, long ate) {
        quedas.put(servico, new long[] {de, ate});
    }

    /** Entrega o que vence neste segundo. */
    public void entregar(long t) {
        agora = t;
        while (!fila.isEmpty() && fila.peek().quando() <= t) {
            Envelope e = fila.poll();
            long[] q = quedas.get(e.servico());
            if (q != null && t >= q[0] && t < q[1]) {
                fila.add(new Envelope(q[1], e.seq(), e.servico(), e.acao(), e.mensagem()));   // espera, na mesma ordem
                continue;
            }
            anotar(e.mensagem().pedido().id(), "    " + e.servico() + " recebe " + e.mensagem().nome());
            e.acao().accept(e.mensagem());
        }
    }

    public long agora() {
        return agora;
    }

    public boolean vazio() {
        return fila.isEmpty();
    }

    public List<Assinatura> assinaturas() {
        return List.copyOf(assinaturas);
    }

    /** Quem publicou cada mensagem, até agora. */
    public Map<String, Set<String>> emissores() {
        return emissores;
    }

    /** Tudo o que aconteceu com um pedido, em todos os serviços: o que, na vida real, está espalhado em quatro logs. */
    public List<String> rastro(long pedido) {
        return rastro.getOrDefault(pedido, List.of());
    }

    private void anotar(long pedido, String texto) {
        rastro.computeIfAbsent(pedido, k -> new ArrayList<>()).add(String.format("%4d s  %s", agora, texto));
    }
}
