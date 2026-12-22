package softwarearchitecture.connectivity.returnfiles;

import softwarearchitecture.common.Console;
import softwarearchitecture.connectivity.returnfiles.after.Importador;
import softwarearchitecture.connectivity.returnfiles.after.LeitorAurora;
import softwarearchitecture.connectivity.returnfiles.after.LeitorBoreal;
import softwarearchitecture.connectivity.returnfiles.after.LeitorDeArquivo;
import softwarearchitecture.connectivity.returnfiles.after.LinhaEmQuarentena;
import softwarearchitecture.connectivity.returnfiles.after.Registro;
import softwarearchitecture.connectivity.returnfiles.after.RegistroDeLancamentos;
import softwarearchitecture.connectivity.returnfiles.after.Relatorio;
import softwarearchitecture.connectivity.returnfiles.before.ImportadorIngenuo;
import softwarearchitecture.connectivity.simulator.Arquivo;
import softwarearchitecture.connectivity.simulator.ArquivosDoBanco;
import softwarearchitecture.connectivity.simulator.CaixaPostal;
import softwarearchitecture.connectivity.simulator.Lancamento;
import softwarearchitecture.connectivity.simulator.SimuladorDeBancos;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


import static softwarearchitecture.connectivity.simulator.Lancamento.Tipo.CREDITO;
import static softwarearchitecture.connectivity.simulator.Lancamento.Tipo.CREDITO_AGENDADO;
import static softwarearchitecture.connectivity.simulator.Lancamento.Tipo.DEVOLUCAO;

/**
 * Conectividade bancária: ingestão idempotente de arquivos de retorno.
 * O Boreal não tem webhook nem consulta: os créditos nas contas das lojas chegam num arquivo por dia, numa caixa
 * postal. O arquivo chega repetido com outro nome, cortado, retificado, com um código novo, e o processo que o lê
 * cai no meio. Os cenários 2 a 6 usam os mesmos 8 lançamentos do simulador da página.
 */
public final class ArquivosDeRetornoDemo {

    private static final long SEMENTE = 14;
    private static final LocalDate DIA = LocalDate.of(2026, 3, 2);

    private static final List<Lancamento> DO_DIA = List.of(
            new Lancamento(1001, "loja-1", 12_000, CREDITO),
            new Lancamento(1002, "loja-2", 35_000, CREDITO),
            new Lancamento(1003, "loja-1", 8_990, CREDITO),
            new Lancamento(1004, "loja-3", 120_000, CREDITO),
            new Lancamento(1005, "loja-2", 4_500, DEVOLUCAO),
            new Lancamento(1006, "loja-4", 61_000, CREDITO),
            new Lancamento(1007, "loja-3", 7_550, CREDITO),
            new Lancamento(1008, "loja-1", 23_000, CREDITO));

    private static final List<Lancamento> ATRASADOS = List.of(
            new Lancamento(1009, "loja-4", 41_000, CREDITO),
            new Lancamento(1010, "loja-2", 6_460, CREDITO));

    /** O que pode acontecer num dia. {@code quedaNoCredito} 0 quer dizer que o processo não cai. */
    record Incidentes(boolean truncado, boolean codigoNovo, int quedaNoCredito, boolean reenvio, boolean retificador) {

        static final Incidentes NENHUM = new Incidentes(false, false, 0, false, false);
    }

    public static void main(String[] args) {
        cenario1DoisLayouts();
        cenarioDoDia("2. Reenvio com outro nome: o nome não identifica o arquivo",
                new Incidentes(false, false, 0, true, false),
                "O hash do conteúdo pega o reenvio sem abrir o arquivo; o nome, não.");
        cenarioDoDia("3. Retificador cumulativo: as linhas de antes, duas novas e uma com outro valor",
                new Incidentes(false, false, 0, false, true),
                "O hash não ajuda (o conteúdo mudou). Quem separa o novo do repetido é o NSU de cada linha.");
        cenarioDoDia("4. Arquivo cortado: a plataforma lê enquanto o banco ainda grava",
                new Incidentes(true, false, 0, false, false),
                "Sem trailer, o arquivo não está completo: o depois recusa e lê a versão inteira na varredura seguinte.");
        cenarioDoDia("5. Código novo: o banco passou a mandar o 17 sem avisar",
                new Incidentes(false, true, 0, false, false),
                "Uma linha que ninguém sabe ler vai para a quarentena; as outras não ficam esperando por ela.");
        cenarioDoDia("6. Queda no meio: o processo morre no 6º crédito",
                new Incidentes(false, false, 6, false, false),
                "Cada linha é uma transação com a marca do NSU: depois de reiniciar, o que já foi aplicado é pulado.");
        cenario7UmMes();
    }

    private static void cenario1DoisLayouts() {
        Console.title("1. Dois bancos, dois layouts, um só modelo de lançamento");
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        for (LeitorDeArquivo leitor : List.<LeitorDeArquivo>of(new LeitorBoreal(), new LeitorAurora())) {
            ArquivosDoBanco banco = sim.arquivos(leitor.banco());
            Arquivo arquivo = banco.retorno("RET_" + leitor.banco().toUpperCase() + "_" + DIA.format(DateTimeFormatter.BASIC_ISO_DATE) + ".txt",
                    DIA, banco.sortearLancamentos(3));
            Console.section(arquivo.nome());
            arquivo.conteudo().lines().forEach(l -> Console.say("│ %s", l));
            for (Registro r : leitor.ler(arquivo.nome(), arquivo.conteudo()).registros()) {
                Console.say("→ %s NSU %d  %-7s %-9s %s", r.banco(), r.nsu(), r.conta(), r.natureza(), Console.brl(r.centavos()));
            }
        }
        System.out.println();
        Console.say("Cada banco tem o seu leitor. Dali em diante, o pipeline só vê registros, e o NSU é único por banco.");
    }

    private static void cenarioDoDia(String titulo, Incidentes incidentes, String conclusao) {
        Console.title(titulo);
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        Plataforma p = new Plataforma(true);
        p.dia(sim.arquivos("Boreal"), DIA, DO_DIA, ATRASADOS, incidentes);
        p.resumo();
        Console.say(conclusao);
    }

    private static void cenario7UmMes() {
        Console.title("7. Um mês de arquivos do Boreal, com os incidentes sorteados pela semente " + SEMENTE);
        SimuladorDeBancos sim = new SimuladorDeBancos(SEMENTE);
        ArquivosDoBanco boreal = sim.arquivos("Boreal");
        Plataforma p = new Plataforma(false);
        int dias = 0, lancamentos = 0, truncados = 0, codigos = 0, quedas = 0, reenvios = 0, retificadores = 0;
        for (LocalDate dia = DIA; dias < 20; dia = dia.plusDays(1)) {
            if (dia.getDayOfWeek() == DayOfWeek.SATURDAY || dia.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }
            int n = 6 + (int) sim.sortearAte(6);
            List<Lancamento> doDia = boreal.sortearLancamentos(n);
            Incidentes inc = new Incidentes(sim.sortear(0.2), sim.sortear(0.1),
                    sim.sortear(0.15) ? 1 + (int) sim.sortearAte(n - 1) : 0, sim.sortear(0.25), sim.sortear(0.2));
            List<Lancamento> atrasados = inc.retificador() ? boreal.sortearLancamentos(2) : List.of();
            p.dia(boreal, dia, doDia, atrasados, inc);
            dias++;
            lancamentos += n + atrasados.size();
            truncados += inc.truncado() ? 1 : 0;
            codigos += inc.codigoNovo() ? 1 : 0;
            quedas += inc.quedaNoCredito() > 0 ? 1 : 0;
            reenvios += inc.reenvio() ? 1 : 0;
            retificadores += inc.retificador() ? 1 : 0;
        }
        Console.say("%d dias úteis, %d lançamentos", dias, lancamentos);
        Console.say("incidentes: %s, %s, %s, %s, %s", n(reenvios, "reenvio", "reenvios"),
                n(retificadores, "retificador", "retificadores"), n(truncados, "arquivo lido pela metade", "arquivos lidos pela metade"),
                n(codigos, "com código novo", "com código novo"), n(quedas, "queda", "quedas"));
        p.resumo();
        Console.say("Sem semente nova, a mesma execução se repete: é o que o exemplo 18 vai usar para testar o pipeline.");
    }

    private static String n(int quantidade, String singular, String plural) {
        return quantidade + " " + (quantidade == 1 ? singular : plural);
    }

    /** A caixa postal do Boreal, lida pelas duas versões, cada uma com as suas contas. */
    private static final class Plataforma {

        private final boolean verbosa;
        private final CaixaPostal caixa = new CaixaPostal();
        private final Contas contasAntes = new Contas();
        private final Contas contasDepois = new Contas();
        private final ImportadorIngenuo antes = new ImportadorIngenuo(contasAntes);
        private final RegistroDeLancamentos registro = new RegistroDeLancamentos(contasDepois);
        private final Importador depois = new Importador(new LeitorBoreal(), registro);
        private final Map<String, Long> esperado = new LinkedHashMap<>();   // por NSU
        private boolean codigoNovoCorrigido;

        Plataforma(boolean verbosa) {
            this.verbosa = verbosa;
        }

        void dia(ArquivosDoBanco boreal, LocalDate dia, List<Lancamento> lancamentos, List<Lancamento> atrasados, Incidentes inc) {
            String nome = "RET_BOREAL_" + dia.format(DateTimeFormatter.BASIC_ISO_DATE) + ".txt";
            List<Lancamento> doArquivo = new ArrayList<>(lancamentos);
            if (inc.codigoNovo()) {
                doArquivo.set(3, doArquivo.get(3).comTipo(CREDITO_AGENDADO));
            }
            lancamentos.forEach(this::esperar);
            Arquivo completo = boreal.retorno(nome, dia, doArquivo);
            if (inc.truncado()) {
                int metade = doArquivo.size() / 2;
                caixa.depositar(ArquivosDoBanco.truncado(completo, metade));
                contar("07:58  a plataforma lista a caixa enquanto o banco grava: %s com %d de %d linhas, sem trailer",
                        nome, metade, doArquivo.size());
                varrer();
            }
            caixa.depositar(completo);
            contar("08:00  chega %s: %d lançamentos, %s", nome, doArquivo.size(), Console.brl(soma(doArquivo)));
            if (inc.quedaNoCredito() > 0) {
                contasAntes.programarQuedaNoCredito(inc.quedaNoCredito());
                contasDepois.programarQuedaNoCredito(inc.quedaNoCredito());
                contar("       (o processo vai cair no %dº crédito, nas duas versões)", inc.quedaNoCredito());
            }
            varrer();
            contar("12:00  próxima varredura%s", inc.quedaNoCredito() > 0 ? ", com o processo reiniciado" : "");
            varrer();
            if (inc.reenvio()) {
                caixa.depositar(completo.renomeado(nome.replace(".txt", "_REENVIO.txt")));
                contar("14:00  o banco reenvia o mesmo conteúdo com outro nome");
                varrer();
            }
            if (inc.retificador()) {
                List<Lancamento> cumulativo = new ArrayList<>(doArquivo);
                int k = cumulativo.size() - 2;
                Lancamento original = cumulativo.get(k);
                cumulativo.set(k, original.comValor(original.centavos() * 10));
                cumulativo.addAll(atrasados);
                atrasados.forEach(this::esperar);
                caixa.depositar(boreal.retorno(nome.replace(".txt", "_RETIFICADOR.txt"), dia, cumulativo));
                contar("18:00  chega um retificador: as %d linhas, %d atrasadas, e o NSU %d com %s em vez de %s",
                        doArquivo.size(), atrasados.size(), original.nsu(),
                        Console.brl(original.centavos() * 10), Console.brl(original.centavos()));
                varrer();
            }
            if (inc.codigoNovo() && !codigoNovoCorrigido) {
                codigoNovoCorrigido = true;
                List<LinhaEmQuarentena> guardadas = depois.quarentena();
                antes.aceitarCodigo("17");
                depois.leitor().aprender("17", Registro.Natureza.CREDITO);
                contar("18:30  o time descobre que 17 é crédito agendado e corrige as duas versões");
                int reprocessadas = depois.reprocessarQuarentena();
                contar("       depois: reprocessa a quarentena (%s) → %s", String.join("; ", guardadas.stream()
                        .map(l -> "linha " + l.numero() + " de " + l.arquivo() + ", " + l.motivo()).toList()),
                        n(reprocessadas, "aplicada", "aplicadas"));
                varrer();
            }
        }

        private void varrer() {
            List<String> a;
            try {
                a = antes.varrer(caixa);
            } catch (QuedaDoProcesso q) {
                a = List.of("o processo caiu no meio do arquivo");
            }
            List<String> d;
            try {
                d = depois.varrer(caixa).stream().map(Relatorio::toString).toList();
            } catch (QuedaDoProcesso q) {
                d = List.of("o processo caiu no meio do arquivo");
            }
            if (!verbosa) {
                return;
            }
            if (a.isEmpty() && d.isEmpty()) {
                Console.say("       nada novo nas duas versões");
                return;
            }
            if (a.isEmpty()) {
                Console.say("       antes:  nada novo: todos os nomes na caixa já foram importados");
            }
            a.forEach(o -> Console.say("       antes:  %s", o));
            d.forEach(o -> Console.say("       depois: %s", o));
        }

        private void contar(String fmt, Object... args) {
            if (verbosa) {
                Console.say(fmt, args);
            }
        }

        private void esperar(Lancamento l) {
            esperado.put("Boreal:" + l.nsu(), l.centavos());
        }

        void resumo() {
            long total = esperado.values().stream().mapToLong(Long::longValue).sum();
            System.out.println();
            Console.say("esperado nas contas das lojas: %s", Console.brl(total));
            linha("antes", contasAntes);
            linha("depois", contasDepois);
            if (!registro.paraAnalise().isEmpty()) {
                Console.say("depois: %d %s para análise, sem crédito até alguém decidir; por exemplo NSU %d: %s aplicado, %s no retificador",
                        registro.paraAnalise().size(), registro.paraAnalise().size() == 1 ? "conflito" : "conflitos",
                        registro.paraAnalise().get(0).aplicado().nsu(),
                        Console.brl(registro.paraAnalise().get(0).aplicado().centavos()),
                        Console.brl(registro.paraAnalise().get(0).novo().centavos()));
            }
        }

        /** Por lançamento: o que não foi creditado nenhuma vez falta; o resto do que foi creditado é a mais. */
        private void linha(String versao, Contas contas) {
            long faltando = 0;
            for (Map.Entry<String, Long> e : esperado.entrySet()) {
                if (contas.vezes(e.getKey()) == 0) {
                    faltando += e.getValue();
                }
            }
            long total = esperado.values().stream().mapToLong(Long::longValue).sum();
            long aMais = contas.total() - (total - faltando);
            Console.say("%-7s creditado %-13s a mais %-13s faltando %s", versao + ":", Console.brl(contas.total()),
                    Console.brl(aMais), Console.brl(faltando));
        }

        private static long soma(List<Lancamento> l) {
            return l.stream().mapToLong(Lancamento::centavos).sum();
        }
    }
}
