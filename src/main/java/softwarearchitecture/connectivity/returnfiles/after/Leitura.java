package softwarearchitecture.connectivity.returnfiles.after;

import softwarearchitecture.common.Console;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** O que um leitor tirou de um arquivo: registros, linhas em quarentena e o que o cabeçalho e o trailer declaram. */
public final class Leitura {

    private final List<Registro> registros = new ArrayList<>();
    private final List<LinhaEmQuarentena> quarentena = new ArrayList<>();
    private boolean temCabecalho;
    private Integer quantidadeDeclarada;
    private Long totalDeclarado;
    private int linhasDeDetalhe;
    private long somaDasLinhas;

    void cabecalho() {
        temCabecalho = true;
    }

    void detalhe(long centavos) {
        linhasDeDetalhe++;
        somaDasLinhas += centavos;
    }

    void registro(Registro r) {
        registros.add(r);
    }

    void quarentena(LinhaEmQuarentena l) {
        quarentena.add(l);
    }

    void trailer(int quantidade, long total) {
        quantidadeDeclarada = quantidade;
        totalDeclarado = total;
    }

    public List<Registro> registros() {
        return List.copyOf(registros);
    }

    public List<LinhaEmQuarentena> linhasEmQuarentena() {
        return List.copyOf(quarentena);
    }

    // <region estrutura>
    /** O arquivo inteiro confere? Um arquivo que não confere não é processado em parte: espera a próxima versão. */
    public Optional<String> problemaNaEstrutura() {
        if (!temCabecalho) {
            return Optional.of("sem cabeçalho");
        }
        if (quantidadeDeclarada == null) {
            return Optional.of("sem trailer: o banco ainda está gravando, ou o arquivo foi cortado");
        }
        if (quantidadeDeclarada != linhasDeDetalhe) {
            return Optional.of("o trailer declara " + quantidadeDeclarada + " linhas, o arquivo tem " + linhasDeDetalhe);
        }
        if (totalDeclarado != somaDasLinhas) {
            return Optional.of("o trailer declara " + Console.brl(totalDeclarado) + ", as linhas somam " + Console.brl(somaDasLinhas));
        }
        return Optional.empty();
    }
    // </region>
}
