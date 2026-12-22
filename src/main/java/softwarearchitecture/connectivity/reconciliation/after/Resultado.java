package softwarearchitecture.connectivity.reconciliation.after;

import softwarearchitecture.common.Console;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** O resultado da conciliação de um dia: o que bateu, o que se resolveu sozinho, o que está a caminho e as quebras. */
public final class Resultado {

    public enum TipoDeQuebra {
        SO_NO_BANCO("só no banco"),
        SO_NA_PLATAFORMA("só na plataforma"),
        DIVERGENCIA("divergência");

        private final String rotulo;

        TipoDeQuebra(String rotulo) {
            this.rotulo = rotulo;
        }
    }

    /** Uma quebra é um caso para alguém resolver. */
    public record Quebra(TipoDeQuebra tipo, String referencia, long centavos, String detalhe) {

        @Override
        public String toString() {
            return tipo.rotulo + ": " + referencia + " " + Console.brl(centavos) + " (" + detalhe + ")";
        }
    }

    static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM");

    private final LocalDate dia;
    private int conciliadas;
    private int tarifas;
    private int devolucoes;
    private int devolucoesDeCopia;
    private final List<Transferencia> emTransito = new ArrayList<>();
    private final List<Quebra> quebras = new ArrayList<>();

    Resultado(LocalDate dia) {
        this.dia = dia;
    }

    void conciliada() {
        conciliadas++;
    }

    void tarifa() {
        tarifas++;
    }

    void devolucao() {
        devolucoes++;
    }

    void devolucaoDeCopia() {
        devolucoesDeCopia++;
    }

    void emTransito(Transferencia t) {
        emTransito.add(t);
    }

    void quebra(TipoDeQuebra tipo, String referencia, long centavos, String detalhe) {
        quebras.add(new Quebra(tipo, referencia, centavos, detalhe));
    }

    public int conciliadas() {
        return conciliadas;
    }

    public int tarifas() {
        return tarifas;
    }

    public int devolucoes() {
        return devolucoes;
    }

    public int devolucoesDeCopia() {
        return devolucoesDeCopia;
    }

    public List<Transferencia> emTransito() {
        return List.copyOf(emTransito);
    }

    public List<Quebra> quebras() {
        return List.copyOf(quebras);
    }

    /** Uma linha de resumo. As quebras vêm à parte, uma por linha. */
    public String resumo() {
        StringBuilder s = new StringBuilder(conciliadas + (conciliadas == 1 ? " conciliada" : " conciliadas"));
        if (tarifas + devolucoes + devolucoesDeCopia > 0) {
            s.append(", resolvidas sozinhas: ");
            List<String> auto = new ArrayList<>();
            if (tarifas > 0) {
                auto.add(tarifas + (tarifas == 1 ? " tarifa" : " tarifas"));
            }
            if (devolucoes > 0) {
                auto.add(devolucoes + (devolucoes == 1 ? " devolução estornada" : " devoluções estornadas"));
            }
            if (devolucoesDeCopia > 0) {
                auto.add(devolucoesDeCopia + (devolucoesDeCopia == 1 ? " devolução de execução em dobro" : " devoluções de execução em dobro"));
            }
            s.append(String.join(" e ", auto));
        }
        if (!emTransito.isEmpty()) {
            s.append(", ").append(emTransito.size()).append(" em trânsito (")
                    .append(String.join(", ", emTransito.stream().map(t -> t.referencia() + " liquida em " + t.liquidacaoEsperada().format(DIA)).toList()))
                    .append(")");
        }
        s.append(quebras.isEmpty() ? ", nenhuma quebra" : ", " + quebras.size() + (quebras.size() == 1 ? " quebra" : " quebras"));
        return s.toString();
    }

    public LocalDate dia() {
        return dia;
    }
}
