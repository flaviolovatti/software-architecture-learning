package softwarearchitecture.testing.load;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.cells.Plataforma;
import softwarearchitecture.connectivity.cells.after.PlataformaEmCelulas;
import softwarearchitecture.connectivity.cells.before.PoolCompartilhado;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;
import softwarearchitecture.testing.load.after.ChegadasAbertas;
import softwarearchitecture.testing.load.before.UsuariosVirtuais;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.LongToDoubleFunction;

/**
 * Qualidade e testes: load testing.
 * O sistema sob teste é a plataforma do exemplo 17, nas duas versões, sobre o simulador de bancos: a mesma capacidade,
 * o mesmo banco que piora para todos acima dela. O que muda é o teste: usuários virtuais que esperam a resposta
 * (modelo fechado) ou chegadas na taxa do roteiro (modelo aberto), latência do envio ou da chegada, média ou
 * percentis, clientes que repetem ou não, uma carga só ou uma rampa.
 */
public final class CargaDemo {

    private static final long SEMENTE = 19;
    private static final BiFunction<SimuladorDeBancos, Gerador, Plataforma> CELULAS = (s, g) -> new PlataformaEmCelulas(s, g, 4);
    private static final BiFunction<SimuladorDeBancos, Gerador, Plataforma> POOL = PoolCompartilhado::new;

    public static void main(String[] args) {
        cenario1ModeloFechado();
        cenario2Rampa();
        cenario3ClientesQueRepetem();
        cenario4MediaEPercentis();
    }

    private static void cenario1ModeloFechado() {
        Console.title("1. O modelo fechado esconde a fila: o Boreal atende só 8 por segundo por 2 minutos");
        int segundos = 600;
        SimuladorDeBancos s1 = new SimuladorDeBancos(SEMENTE);
        borealLento(s1, 120, 240);
        Map<String, Integer> usuarios = new LinkedHashMap<>();
        usuarios.put("Aurora", 120);
        usuarios.put("Boreal", 80);
        usuarios.put("Cerrado", 60);
        UsuariosVirtuais fechado = new UsuariosVirtuais(segundos, nomes(), usuarios);
        Rodada.rodar(s1, fechado, CELULAS.apply(s1, fechado), segundos);

        SimuladorDeBancos s2 = new SimuladorDeBancos(SEMENTE);
        borealLento(s2, 120, 240);
        ChegadasAbertas aberto = new ChegadasAbertas(s2, segundos, t -> 50, false);
        Rodada.rodar(s2, aberto, CELULAS.apply(s2, aberto), segundos);

        Medidas f = fechado.medidas();
        Medidas fp = fechado.medidasDoPrevisto();
        Medidas a = aberto.medidas();
        Console.say("260 usuários virtuais, 1 pedido a cada 2 s cada (fechado) × 130 chegadas por segundo (aberto); plataforma do exemplo 17");
        System.out.println();
        Console.say("%-44s %16s %16s", "do minuto 2 ao 5", "fechado", "aberto");
        Console.say("%-44s %16s %16s", "pedidos que o teste devia mandar", milhar(130 * 180), milhar(a.enviados(120, 300)));
        Console.say("%-44s %16s %16s", "pedidos que de fato saíram", milhar(f.enviados(120, 300)), milhar(a.enviados(120, 300)));
        Console.say("%-44s %16s %16s", "pedidos perdidos (o cliente desistiu)", milhar(f.perdidos(120, 300)), milhar(a.perdidos(120, 300)));
        Console.say("%-44s %16s %16s", "latência média, do envio", segundos(f.media(120, 300)), segundos(a.media(120, 300)));
        Console.say("%-44s %16s %16s", "p99, do envio", f.percentil(120, 300, 99) + " s", a.percentil(120, 300, 99) + " s");
        Console.say("%-44s %16s %16s", "p99, de quando o pedido devia sair", fp.percentil(120, 300, 99) + " s", a.percentil(120, 300, 99) + " s");
        System.out.println();
        Console.say("o usuário virtual que espera o Boreal não manda o próximo: o teste alivia a carga justo quando o sistema piora");
        Console.say("e a latência medida do envio não conta o tempo que o pedido esperou para sair (coordinated omission)");
    }

    private static void cenario2Rampa() {
        Console.title("2. A rampa: onde está o joelho, e o que acontece depois dele");
        int[] degraus = {25, 50, 75, 90, 100, 110, 125, 150};
        int porDegrau = 120;
        int segundos = degraus.length * porDegrau;
        LongToDoubleFunction rampa = t -> degraus[(int) Math.min(degraus.length - 1, t / porDegrau)];
        Medidas antes = aberto(POOL, segundos, rampa, true, null);
        Medidas depois = aberto(CELULAS, segundos, rampa, true, null);
        Console.say("modelo aberto, clientes que desistem em 30 s e repetem uma vez; 2 minutos por degrau; 100%% = 260 por segundo");
        System.out.println();
        Console.say("%-9s %31s   %31s", "", "antes: frota única", "depois: células");
        Console.say("%-9s %10s %10s %10s   %10s %10s %10s", "carga", "vazão/s", "p99", "perdidos", "vazão/s", "p99", "perdidos");
        for (int i = 0; i < degraus.length; i++) {
            int de = i * porDegrau, ate = de + porDegrau;
            Console.say("%-9s %10d %10s %10s   %10d %10s %10s", degraus[i] + "%",
                    antes.concluidos(de, ate) / porDegrau, p99(antes, de, ate), porcento(antes.perdidos(de, ate), antes.enviados(de, ate)),
                    depois.concluidos(de, ate) / porDegrau, p99(depois, de, ate), porcento(depois.perdidos(de, ate), depois.enviados(de, ate)));
        }
        System.out.println();
        Console.say("antes, passar do joelho derruba a vazão: o banco piora para todos e as repetições pioram o banco");
        Console.say("depois, a vazão para no teto: degradação, não colapso");
        System.out.println();
        Medidas dez110 = aberto(CELULAS, 600, t -> 110, true, null);
        Medidas dez125 = aberto(CELULAS, 600, t -> 125, true, null);
        Console.say("depois, a 110%%, quase nada se perde no degrau: a fila ainda está enchendo, e o primeiro sinal é o p99");
        Console.say("10 minutos parados em 110%%: p99 de %s no primeiro minuto e de %s no último; %s perdidos, quase todos no fim",
                p99(dez110, 0, 60), p99(dez110, 540, 600), milhar(dez110.perdidos(0, 600)));
        Console.say("10 minutos parados em 125%%: %s perdidos, %s só no último minuto", milhar(dez125.perdidos(0, 600)), milhar(dez125.perdidos(540, 600)));
    }

    private static void cenario3ClientesQueRepetem() {
        Console.title("3. Clientes que repetem: o mesmo soluço de 1 minuto, com e sem repetição no teste");
        int segundos = 600;
        Console.say("antes (frota única) a 60%% da capacidade; o Boreal atende só 8 por segundo do minuto 2 ao 3");
        System.out.println();
        Console.say("%-48s %16s %16s", "", "sem repetição", "com repetição");
        Medidas sem = aberto(POOL, segundos, t -> 60, false, s -> borealLento(s, 120, 180));
        Medidas com = aberto(POOL, segundos, t -> 60, true, s -> borealLento(s, 120, 180));
        Console.say("%-48s %16s %16s", "pedidos perdidos no total", milhar(sem.perdidos(0, segundos)), milhar(com.perdidos(0, segundos)));
        Console.say("%-48s %16s %16s", "perdidos nos últimos 3 minutos", milhar(sem.perdidos(420, segundos)), milhar(com.perdidos(420, segundos)));
        Console.say("%-48s %16s %16s", "o teste voltou a ver zero perdas", voltou(sem, 180), voltou(com, 180));
        System.out.println();
        Console.say("sem repetição, o teste vê um soluço e conclui que o sistema se recupera sozinho");
        Console.say("com os clientes repetindo, como os de verdade, o mesmo soluço deixa a plataforma caída: a falha metaestável do exemplo 17");
    }

    private static void cenario4MediaEPercentis() {
        Console.title("4. A média engana: depois (células) a 50% da capacidade, com 20 s de Boreal lento no minuto 5");
        int segundos = 600;
        Medidas m = aberto(CELULAS, segundos, t -> 50, true, s -> borealLento(s, 300, 320));
        Console.say("média %s · p50 %d s · p90 %d s · p99 %d s · p99,9 %d s · máximo %d s", segundos(m.media(0, segundos)),
                m.percentil(0, segundos, 50), m.percentil(0, segundos, 90), m.percentil(0, segundos, 99),
                m.percentil(0, segundos, 99.9), m.percentil(0, segundos, 100));
        int[] faixas = {1, 2, 5, 10, 30};
        int[] h = m.histograma(0, segundos, faixas);
        String[] nomes = {"1 s", "2 s", "3 a 5 s", "6 a 10 s", "11 a 30 s"};
        int total = m.concluidos(0, segundos);
        for (int i = 0; i < faixas.length; i++) {
            Console.say("  %-10s %9s  %s", nomes[i], milhar(h[i]), "█".repeat((int) Math.ceil(40.0 * h[i] / total)));
        }
        Console.say("perdidos: %s de %s", milhar(m.perdidos(0, segundos)), milhar(m.enviados(0, segundos)));
        Console.say("a média diz %s e nada se perdeu; uma transferência em cem esperou %d s ou mais, e é dessa que o cliente reclama",
                segundos(m.media(0, segundos)), m.percentil(0, segundos, 99));
    }

    // ---------------------------------------------------------------- apoio

    private static Medidas aberto(BiFunction<SimuladorDeBancos, Gerador, Plataforma> plataforma, int segundos,
                                  LongToDoubleFunction carga, boolean repete, java.util.function.Consumer<SimuladorDeBancos> bancos) {
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        if (bancos != null) {
            bancos.accept(sim);
        }
        ChegadasAbertas g = new ChegadasAbertas(sim, segundos, carga, repete);
        return Rodada.rodar(sim, g, plataforma.apply(sim, g), segundos);
    }

    private static String p99(Medidas m, int de, int ate) {
        return m.concluidos(de, ate) == 0 ? "—" : m.percentil(de, ate, 99) + " s";
    }

    private static void borealLento(SimuladorDeBancos sim, long desde, long ate) {
        sim.sobCarga("Boreal").degradar(SimuladorDeBancos.INICIO.plusSeconds(desde), SimuladorDeBancos.INICIO.plusSeconds(ate), 8);
    }

    /** O primeiro segundo, a partir de {@code desde}, com 30 s seguidos sem nenhuma perda. */
    private static String voltou(Medidas m, int desde) {
        for (int s = desde; s + 30 <= 600; s++) {
            if (m.perdidos(s, s + 30) == 0) {
                return (s - desde) + " s depois";
            }
        }
        return "não, até o fim";
    }

    private static List<String> nomes() {
        return java.util.stream.IntStream.rangeClosed(1, 40).mapToObj(i -> String.format("loja-%02d", i)).toList();
    }

    private static String segundos(double s) {
        return String.format(Locale.forLanguageTag("pt-BR"), "%.2f s", s);
    }

    private static String porcento(int parte, int total) {
        return total == 0 ? "0%" : String.format(Locale.forLanguageTag("pt-BR"), "%.1f%%", 100.0 * parte / total);
    }

    private static String milhar(long n) {
        return String.format(Locale.forLanguageTag("pt-BR"), "%,d", n);
    }
}
