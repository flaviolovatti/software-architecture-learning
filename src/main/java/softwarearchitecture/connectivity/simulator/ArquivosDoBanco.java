package softwarearchitecture.connectivity.simulator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Os arquivos de retorno de um banco, cada banco no seu layout. O Boreal usa um layout posicional, inspirado no
 * CNAB: cada campo numa posição fixa da linha. O Aurora manda CSV. Os dois têm cabeçalho, linhas de detalhe e um
 * trailer com a quantidade de linhas e a soma dos valores. O Cerrado não manda arquivo: avisa tudo por webhook.
 */
public final class ArquivosDoBanco {

    private final String banco;
    private final SimuladorDeBancos simulador;
    private long proximoNsu = 1001;

    ArquivosDoBanco(String banco, SimuladorDeBancos simulador) {
        this.banco = banco;
        this.simulador = simulador;
    }

    /** Os lançamentos de um dia, sorteados pela semente: contas, valores e uma devolução de vez em quando. */
    public List<Lancamento> sortearLancamentos(int quantidade) {
        List<Lancamento> dia = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            String conta = "loja-" + (1 + simulador.sortearAte(3));
            long centavos = 10 * (500 + simulador.sortearAte(8_500));
            Lancamento.Tipo tipo = simulador.sortear(0.15) ? Lancamento.Tipo.DEVOLUCAO : Lancamento.Tipo.CREDITO;
            dia.add(new Lancamento(proximoNsu++, conta, centavos, tipo));
        }
        return dia;
    }

    /** O arquivo completo, com cabeçalho e trailer, no layout do banco. */
    public Arquivo retorno(String nome, LocalDate dia, List<Lancamento> lancamentos) {
        long total = lancamentos.stream().mapToLong(Lancamento::centavos).sum();
        List<String> linhas = new ArrayList<>();
        if (banco.equals("Boreal")) {
            linhas.add(String.format("0%-10sRETORNO%s", "BOREAL", dia.format(DateTimeFormatter.BASIC_ISO_DATE)));
            for (Lancamento l : lancamentos) {
                linhas.add(String.format("1%08d%-10s%s%013d", l.nsu(), l.conta(), codigoBoreal(l.tipo()), l.centavos()));
            }
            linhas.add(String.format("9%06d%015d", lancamentos.size(), total));
        } else {
            linhas.add("H;AURORA;" + dia);
            for (Lancamento l : lancamentos) {
                linhas.add("D;" + l.nsu() + ";" + l.conta() + ";" + codigoAurora(l.tipo()) + ";" + reais(l.centavos()));
            }
            linhas.add("T;" + lancamentos.size() + ";" + reais(total));
        }
        return new Arquivo(nome, String.join("\n", linhas) + "\n");
    }

    /** O arquivo como aparece para quem lista a caixa enquanto o banco ainda grava: só as primeiras linhas, sem trailer. */
    public static Arquivo truncado(Arquivo completo, int linhasDeDetalhe) {
        List<String> linhas = completo.conteudo().lines().toList();
        return new Arquivo(completo.nome(), String.join("\n", linhas.subList(0, 1 + linhasDeDetalhe)) + "\n");
    }

    private static String codigoBoreal(Lancamento.Tipo tipo) {
        return switch (tipo) {
            case CREDITO -> "06";
            case DEVOLUCAO -> "09";
            case CREDITO_AGENDADO -> "17";
        };
    }

    private static String codigoAurora(Lancamento.Tipo tipo) {
        return switch (tipo) {
            case CREDITO -> "CRED";
            case DEVOLUCAO -> "DEV";
            case CREDITO_AGENDADO -> "CRAG";
        };
    }

    private static String reais(long centavos) {
        return BigDecimal.valueOf(centavos, 2).toPlainString();
    }
}
