package softwarearchitecture.connectivity.cells;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.cells.after.Celula;
import softwarearchitecture.connectivity.cells.after.OndaDeImplantacao;
import softwarearchitecture.connectivity.cells.after.PlataformaEmCelulas;
import softwarearchitecture.connectivity.cells.before.PoolCompartilhado;
import softwarearchitecture.connectivity.simulator.ApiSobCarga;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Conectividade bancária: cell-based architecture, conector quente e tempestade de repetições.
 * 40 lojas mandam transferências por três bancos. Antes, uma frota só com 260 trabalhadores; depois, os mesmos
 * 260 em 4 células, separados por banco dentro de cada uma, com disjuntor, orçamento de repetições e
 * implantação em ondas. Cada cenário roda 10 minutos simulados, segundo a segundo, nas duas versões, com as
 * mesmas chegadas.
 */
public final class CelulasDemo {

    private static final long SEMENTE = 17;
    private static final int DEZ_MINUTOS = 600;
    private static final int CELULAS = 4;

    /** O que muda em cada cenário: picos de lojas, o que acontece com os bancos, e se a v2 é implantada no segundo 120. */
    private record Cenario(List<Lojas.Pico> picos, Consumer<SimuladorDeBancos> bancos, boolean implantarV2) {
    }

    private record Rodada(SimuladorDeBancos sim, Lojas lojas, PlataformaEmCelulas celulas, OndaDeImplantacao onda) {
    }

    public static void main(String[] args) {
        cenario1AsCelulas();
        cenario2ConectorQuente();
        cenario3Tempestade();
        cenario4LojaQuente();
        cenario5Implantacao();
    }

    private static void cenario1AsCelulas() {
        Console.title("1. As células, e um dia normal");
        Cenario normal = new Cenario(List.of(), s -> { }, false);
        Rodada depois = rodarDepois(normal);
        PlataformaEmCelulas p = depois.celulas();
        for (Celula c : p.celulas()) {
            String nomes = depois.lojas().nomes().stream().filter(l -> p.celulaDa(l) == c)
                    .map(l -> l.substring(5)).collect(Collectors.joining(" "));
            Console.say("célula %d: lojas %s", c.numero(), nomes);
        }
        SimuladorDeBancos sim = depois.sim();
        Console.say("em cada célula, trabalhadores só de cada banco: Aurora %d, Boreal %d, Cerrado %d (a capacidade do banco dividida por 4)",
                cota(sim, "Aurora"), cota(sim, "Boreal"), cota(sim, "Cerrado"));
        Console.say("65 por célula, 260 no total: os mesmos 260 da frota única do antes");
        Console.say("carga: metade da capacidade de cada banco; uma loja espera 30 s e repete uma vez");
        System.out.println();
        comparar(rodarAntes(normal), depois);
    }

    private static void cenario2ConectorQuente() {
        Console.title("2. Conector quente: o Boreal atende só 8 por segundo durante 5 minutos");
        Cenario c = new Cenario(List.of(), s -> degradarBoreal(s, 120, 420), false);
        Rodada depois = rodarDepois(c);
        comparar(rodarAntes(c), depois);
        Console.say("antes, os trabalhadores ficam presos esperando o Boreal, e o Aurora e o Cerrado esperam na mesma fila");
        Console.say("depois, toda loja que usa o Boreal sofre: célula não protege de um banco fora; o compartimento protege os outros bancos");
        Console.say("depois, o disjuntor do Boreal abriu %d vezes nas 4 células; o Aurora e o Cerrado seguem com os seus trabalhadores",
                depois.celulas().celulas().stream().mapToInt(x -> x.aberturasDoDisjuntor("Boreal")).sum());
    }

    private static void cenario3Tempestade() {
        Console.title("3. Tempestade de repetições: o Boreal cai por 2 minutos e volta");
        Cenario c = new Cenario(List.of(), s -> degradarBoreal(s, 120, 240), false);
        Rodada antes = rodarAntes(c);
        Rodada depois = rodarDepois(c);
        List<ApiSobCarga.Segundo> a = antes.sim().sobCarga("Boreal").historico();
        List<ApiSobCarga.Segundo> d = depois.sim().sobCarga("Boreal").historico();
        Console.say("Boreal, chamadas e atendidas por segundo (média de cada meio minuto)");
        Console.say("%-7s %11s %18s %18s", "minuto", "capacidade", "antes", "depois");
        for (int ini = 60; ini < 480; ini += 30) {
            Console.say("%-7s %11d %18s %18s", String.format(Locale.ROOT, "%d:%02d", ini / 60, ini % 60),
                    a.get(ini).capacidade(), media(a, ini), media(d, ini));
        }
        System.out.println();
        Console.say("o banco voltou no minuto 4:00");
        Console.say("  a plataforma parou de passar da capacidade dele:  antes %s, depois %s", normalizou(a, 240), normalizou(d, 240));
        Console.say("  as lojas voltaram a ser atendidas no prazo:        antes %s, depois %s",
                semDesistencias(antes.lojas(), 240), semDesistencias(depois.lojas(), 240));
        System.out.println();
        comparar(antes, depois);
        Rodada cincoMinutos = rodarAntes(new Cenario(List.of(), s -> degradarBoreal(s, 120, 420), false));
        Console.say("antes, 2 minutos de Boreal fora custaram %s transferências; os 5 minutos do cenário 2 custaram %s",
                milhar(antes.lojas().falhas()), milhar(cincoMinutos.lojas().falhas()));
        Console.say("é a falha metaestável: depois do gatilho, o que mantém a plataforma caída é ela mesma");
    }

    private static void cenario4LojaQuente() {
        Console.title("4. Loja quente: a loja-07 pede 60 por segundo a mais pelo Aurora durante 3 minutos");
        Cenario c = new Cenario(List.of(new Lojas.Pico("loja-07", "Aurora", 120, 300, 60)), s -> { }, false);
        Rodada antes = rodarAntes(c);
        Rodada depois = rodarDepois(c);
        comparar(antes, depois);
        Console.say("Aurora, maior número de chamadas num segundo: antes %d, depois %d (capacidade 120)",
                pico(antes.sim(), "Aurora"), pico(depois.sim(), "Aurora"));
        Console.say("o pico, sozinho, cabe no Aurora (60 + 60 = 120); antes, as repetições passam do limite, o banco piora para todos e a frota cai");
        Console.say("depois, a célula %d tem teto (30 trabalhadores para o Aurora): a loja-07 e as vizinhas perdem, as outras 30 lojas não percebem",
                depois.celulas().celulaDa("loja-07").numero());
    }

    private static void cenario5Implantacao() {
        Console.title("5. Implantação ruim: a v2 do conector quebra o Cerrado");
        Cenario c = new Cenario(List.of(), s -> { }, true);
        Rodada antes = rodarAntes(c);
        Rodada depois = rodarDepois(c);
        Console.say("antes:  segundo 120: V2 na frota inteira; segundo 420: alguém vê o alerta e reverte");
        depois.onda().eventos().forEach(e -> Console.say("depois: %s", e));
        System.out.println();
        comparar(antes, depois);
    }

    // ---------------------------------------------------------------- rodadas

    private static Rodada rodarAntes(Cenario c) {
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Lojas lojas = Lojas.gerar(sim, DEZ_MINUTOS, c.picos());
        c.bancos().accept(sim);
        PoolCompartilhado pool = new PoolCompartilhado(sim, lojas);
        Simulacao.rodar(sim, lojas, pool, t -> {
            if (c.implantarV2() && t == 120) {
                pool.implantar(Versao.V2);
            }
            if (c.implantarV2() && t == 420) {
                pool.implantar(Versao.V1);
            }
        });
        return new Rodada(sim, lojas, null, null);
    }

    private static Rodada rodarDepois(Cenario c) {
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Lojas lojas = Lojas.gerar(sim, DEZ_MINUTOS, c.picos());
        c.bancos().accept(sim);
        PlataformaEmCelulas plataforma = new PlataformaEmCelulas(sim, lojas, CELULAS);
        OndaDeImplantacao onda = new OndaDeImplantacao(plataforma.celulas());
        Simulacao.rodar(sim, lojas, plataforma, t -> {
            if (c.implantarV2() && t == 120) {
                onda.iniciar(Versao.V2, t);
            }
            onda.segundo(t);
        });
        return new Rodada(sim, lojas, plataforma, onda);
    }

    private static void degradarBoreal(SimuladorDeBancos sim, long desde, long ate) {
        sim.sobCarga("Boreal").degradar(SimuladorDeBancos.INICIO.plusSeconds(desde), SimuladorDeBancos.INICIO.plusSeconds(ate), 8);
    }

    // ---------------------------------------------------------------- medidas

    private static int cota(SimuladorDeBancos sim, String banco) {
        return sim.sobCarga(banco).capacidadeNominal() / CELULAS;
    }

    private static String media(List<ApiSobCarga.Segundo> h, int ini) {
        List<ApiSobCarga.Segundo> meio = h.subList(ini, ini + 30);
        return String.format(Locale.ROOT, "%5.0f / %3.0f", meio.stream().mapToInt(ApiSobCarga.Segundo::chamadas).average().orElse(0),
                meio.stream().mapToInt(ApiSobCarga.Segundo::atendidas).average().orElse(0));
    }

    /** O primeiro segundo, a partir de {@code desde}, em que a plataforma fica 30 s seguidos dentro da capacidade. */
    private static String normalizou(List<ApiSobCarga.Segundo> h, int desde) {
        for (int s = desde; s + 30 <= h.size(); s++) {
            if (h.subList(s, s + 30).stream().allMatch(x -> x.chamadas() <= x.capacidade())) {
                return s == desde ? "na hora" : (s - desde) + " s depois";
            }
        }
        return "não parou até o fim da janela";
    }

    /** O primeiro segundo, a partir de {@code desde}, com 30 s seguidos sem nenhuma loja desistindo. */
    private static String semDesistencias(Lojas lojas, int desde) {
        List<Integer> d = lojas.desistenciasPorSegundo();
        for (int s = desde; s + 30 <= d.size(); s++) {
            if (d.subList(s, s + 30).stream().allMatch(x -> x == 0)) {
                return (s - desde) + " s depois";
            }
        }
        return "não voltaram até o fim da janela";
    }

    private static int pico(SimuladorDeBancos sim, String banco) {
        return sim.sobCarga(banco).historico().stream().mapToInt(ApiSobCarga.Segundo::chamadas).max().orElse(0);
    }

    private static void comparar(Rodada antes, Rodada depois) {
        Lojas a = antes.lojas();
        Lojas d = depois.lojas();
        Console.say("%-38s %18s %18s", "transferências perdidas (falharam 2×)", "antes", "depois");
        for (String banco : Chamadas.BANCOS) {
            Console.say("  %-36s %18s %18s", banco, deQuantas(a.falhas(banco), a.transferencias(banco)),
                    deQuantas(d.falhas(banco), d.transferencias(banco)));
        }
        Console.say("%-38s %18s %18s", "lojas afetadas (mais de 1% perdido)", a.lojasAfetadas() + " de " + Lojas.QUANTAS,
                d.lojasAfetadas() + " de " + Lojas.QUANTAS);
        Console.say("%-38s %18s %18s", "concluídas depois que a loja desistiu", milhar(a.tarde()), milhar(d.tarde()));
        Console.say("%-38s %18s %18s", "chamadas aos bancos", milhar(chamadas(antes.sim())), milhar(chamadas(depois.sim())));
    }

    private static int chamadas(SimuladorDeBancos sim) {
        return Chamadas.BANCOS.stream().mapToInt(b -> sim.sobCarga(b).historico().stream().mapToInt(ApiSobCarga.Segundo::chamadas).sum()).sum();
    }

    private static String deQuantas(int parte, int total) {
        return milhar(parte) + " de " + milhar(total);
    }

    private static String milhar(int n) {
        return String.format(Locale.forLanguageTag("pt-BR"), "%,d", n);
    }
}
