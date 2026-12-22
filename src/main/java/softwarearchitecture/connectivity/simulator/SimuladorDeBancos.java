package softwarearchitecture.connectivity.simulator;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

/**
 * Simulador de bancos compartilhado pela trilha de conectividade bancária (exemplos 11 a 17, e o 18 para testes).
 *
 * Nasce determinístico: o tempo vem do {@link Relogio} do simulador, e tudo o que é sorteado sai de um único
 * {@link Random} criado a partir da semente. A mesma semente reproduz exatamente a mesma execução.
 * Nada aqui usa threads. Cada falha entra no exemplo que precisa dela: o 12 trouxe o timeout (pedido ou resposta
 * perdidos), programado pelo cenário ou sorteado pela semente; o 13 trouxe os webhooks, entregues pelo menos uma vez;
 * o 14 trouxe os arquivos de retorno, que chegam repetidos, cortados ou com um código novo; o 15 trouxe o extrato de
 * liquidação, com a TED que liquida no dia útil seguinte, as tarifas e as devoluções; o 16 trouxe a API de
 * consentimentos do Open Finance, em que o cliente revoga no banco sem a plataforma saber; o 17 trouxe a capacidade
 * de cada banco, que piora para todos quando é excedida.
 */
public final class SimuladorDeBancos {

    public static final Instant INICIO = Instant.parse("2026-03-02T12:00:00Z");

    private final Relogio relogio = new Relogio(INICIO);
    private final Random sorteio;
    private final Map<String, BancoSimulado> bancos = new LinkedHashMap<>();
    private final List<Execucao> execucoes = new ArrayList<>();
    private final Map<String, ArquivosDoBanco> arquivos = new LinkedHashMap<>();
    private final Map<String, ExtratosDoBanco> extratos = new LinkedHashMap<>();
    private final Map<String, OpenFinanceDoBanco> openFinance = new LinkedHashMap<>();
    private final Map<String, ApiSobCarga> sobCarga = new LinkedHashMap<>();
    private final Deque<Falha> falhasProgramadas = new ArrayDeque<>();
    private double chanceDeFalha;

    /** Uma transferência que o banco de fato executou: a verdade que só o simulador conhece. */
    public record Execucao(String banco, PedidoDeTransferencia pedido, Instant instante) {
    }

    public SimuladorDeBancos(long semente) {
        this.sorteio = new Random(semente);
        for (BancoSimulado b : List.of(new BancoAurora(), new BancoBoreal(), new BancoCerrado())) {
            bancos.put(b.nome(), b);
        }
    }

    public Relogio relogio() {
        return relogio;
    }

    public Collection<BancoSimulado> bancos() {
        return bancos.values();
    }

    /** O banco informa um fato sobre uma transferência: a mensagem sai no dialeto dele, com a hora do simulador. */
    public MensagemDoBanco informar(String banco, String idTransferencia, Operacao operacao, Fato fato) {
        BancoSimulado b = banco(banco);
        BancoSimulado.Status s = b.descrever(fato, operacao);
        relogio.avancar(Duration.ofSeconds(1));
        return new MensagemDoBanco(b.nome(), idTransferencia, operacao, s.codigo(), s.detalhe(), relogio.agora());
    }

    public Capacidades capacidades(String banco) {
        return banco(banco).capacidades();
    }

    /** As próximas chamadas de envio falham nesta ordem. Depois delas, vale a chance sorteada. */
    public void programarFalhas(Falha... falhas) {
        falhasProgramadas.addAll(List.of(falhas));
    }

    /** Cada envio sem falha programada perde o pedido ou a resposta com esta chance, sorteada pela semente. */
    public void sortearFalhas(double chance) {
        this.chanceDeFalha = chance;
    }

    /**
     * Envia uma transferência ao banco. Se a resposta chega, é o aceite no dialeto do banco.
     * Se algo se perde, quem chamou recebe {@link TempoEsgotado} depois de esperar 10 s, sem saber o que houve.
     */
    public MensagemDoBanco enviar(String banco, PedidoDeTransferencia pedido) {
        BancoSimulado b = banco(banco);
        relogio.avancar(Duration.ofSeconds(1));
        Falha falha = proximaFalha();
        if (falha == Falha.PERDE_PEDIDO) {
            relogio.avancar(Duration.ofSeconds(10));
            throw new TempoEsgotado(banco, pedido.referencia());
        }
        boolean repetida = b.capacidades().aceitaChave() && pedido.chave() != null
                && execucoes.stream().anyMatch(e -> e.banco().equals(banco) && pedido.chave().equals(e.pedido().chave()));
        if (!repetida) {
            execucoes.add(new Execucao(banco, pedido, relogio.agora()));     // o dinheiro saiu
        }
        if (falha == Falha.PERDE_RESPOSTA) {
            relogio.avancar(Duration.ofSeconds(10));
            throw new TempoEsgotado(banco, pedido.referencia());
        }
        BancoSimulado.Status s = b.descrever(Fato.RECEBIDA, pedido.operacao());
        return new MensagemDoBanco(banco, pedido.referencia(), pedido.operacao(), s.codigo(), s.detalhe(), relogio.agora());
    }

    /**
     * Pergunta ao banco se a referência foi executada. Vazio quer dizer "não encontrei", o que pode só significar
     * que a transferência ainda não aparece na consulta (o Cerrado leva 30 s).
     */
    public Optional<MensagemDoBanco> consultar(String banco, String referencia) {
        BancoSimulado b = banco(banco);
        if (!b.capacidades().temConsulta()) {
            throw new UnsupportedOperationException(banco + " não tem consulta");
        }
        relogio.avancar(Duration.ofSeconds(1));
        Instant visivelAte = relogio.agora().minus(b.capacidades().atrasoDaConsulta());
        return execucoes.stream()
                .filter(e -> e.banco().equals(banco) && e.pedido().referencia().equals(referencia))
                .filter(e -> !e.instante().isAfter(visivelAte))
                .findFirst()
                .map(e -> {
                    BancoSimulado.Status s = b.descrever(Fato.RECEBIDA, e.pedido().operacao());
                    return new MensagemDoBanco(banco, referencia, e.pedido().operacao(), s.codigo(), s.detalhe(), relogio.agora());
                });
    }

    /** Quantas vezes o banco executou pedidos com esta referência. Mais de uma é dinheiro saindo em dobro. */
    public long execucoesDe(String banco, String referencia) {
        return execucoes.stream().filter(e -> e.banco().equals(banco) && e.pedido().referencia().equals(referencia)).count();
    }

    /** Todas as execuções, na ordem em que aconteceram. */
    public List<Execucao> execucoes() {
        return List.copyOf(execucoes);
    }

    private Falha proximaFalha() {
        if (!falhasProgramadas.isEmpty()) {
            return falhasProgramadas.poll();
        }
        if (chanceDeFalha > 0 && sorteio.nextDouble() < chanceDeFalha) {
            return sorteio.nextBoolean() ? Falha.PERDE_PEDIDO : Falha.PERDE_RESPOSTA;
        }
        return Falha.NENHUMA;
    }

    private BancoSimulado banco(String nome) {
        BancoSimulado b = bancos.get(nome);
        if (b == null) {
            throw new IllegalArgumentException("banco não simulado: " + nome);
        }
        return b;
    }

    /** Os webhooks que o banco manda, assinados com o segredo combinado com a plataforma. */
    public WebhooksDoBanco webhooks(String banco, String segredo) {
        banco(banco);
        return new WebhooksDoBanco(this, segredo);
    }

    /** Os arquivos de retorno do banco, no layout dele. O Cerrado não manda arquivo. */
    public ArquivosDoBanco arquivos(String banco) {
        banco(banco);
        if (banco.equals("Cerrado")) {
            throw new UnsupportedOperationException("Cerrado não manda arquivo de retorno: avisa tudo por webhook");
        }
        return arquivos.computeIfAbsent(banco, b -> new ArquivosDoBanco(b, this));
    }

    /** O extrato de liquidação do banco, gerado a partir do que ele executou. */
    public ExtratosDoBanco extratos(String banco) {
        banco(banco);
        return extratos.computeIfAbsent(banco, b -> new ExtratosDoBanco(b, this));
    }

    /** A API de consentimentos do banco, no modelo do Open Finance. */
    public OpenFinanceDoBanco openFinance(String banco) {
        banco(banco);
        return openFinance.computeIfAbsent(banco, b -> new OpenFinanceDoBanco(b, relogio));
    }

    /** A API de transferências do banco vista como capacidade: Aurora 120, Boreal 80 e Cerrado 60 chamadas por segundo. */
    public ApiSobCarga sobCarga(String banco) {
        banco(banco);
        int capacidade = switch (banco) {
            case "Aurora" -> 120;
            case "Boreal" -> 80;
            default -> 60;
        };
        return sobCarga.computeIfAbsent(banco, b -> new ApiSobCarga(b, capacidade, relogio));
    }

    /** Sorteia um evento com esta chance. Tudo o que é sorteado sai do mesmo {@link Random} da semente. */
    public boolean sortear(double chance) {
        return chance > 0 && sorteio.nextDouble() < chance;
    }

    /** Sorteia um número entre 0 e {@code limite}, inclusive, do mesmo {@link Random} da semente. */
    public long sortearAte(long limite) {
        return limite <= 0 ? 0 : sorteio.nextLong(limite + 1);
    }

    /** A ordem em que as mensagens chegam, sorteada pela semente: a mesma semente dá sempre a mesma ordem. */
    public <T> List<T> emOrdemDeChegada(List<T> enviadas) {
        List<T> chegada = new ArrayList<>(enviadas);
        Collections.shuffle(chegada, sorteio);
        return chegada;
    }
}
