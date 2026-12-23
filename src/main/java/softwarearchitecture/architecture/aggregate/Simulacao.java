package softwarearchitecture.architecture.aggregate;

import softwarearchitecture.architecture.aggregate.after.Ingresso;
import softwarearchitecture.architecture.aggregate.after.Projecao;
import softwarearchitecture.architecture.aggregate.after.Setor;
import softwarearchitecture.architecture.aggregate.before.Show;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * A mesma carga contra as três fronteiras. Cada rodada é um instante: os pedidos dela leem o estado
 * do começo da rodada, e cada agregado aceita uma gravação por rodada (a versão lida); quem chega depois
 * conflita e volta para a fila. A projeção usada por B e C só vê o que foi gravado até a rodada anterior.
 */
public final class Simulacao {

    /** O que um pedido vai gravar: os agregados que ele toca e a gravação em si. */
    public record Plano(Set<String> agregados, Runnable gravar) {
    }

    public interface Candidato {
        String nome();

        /** Chamado no começo de cada rodada: guarda o estado que os pedidos dela vão ler. */
        void fotografar();

        /** Decide sobre a fotografia e a projeção lida; lança {@link RegraViolada} se a regra disser não. */
        Plano planejar(Compra c, Projecao lida);

        /** Desfaz uma compra gravada (a compensação). */
        void cancelar(Compra c);

        /** As regras que esta fronteira confere dentro da transação. */
        String naTransacao();
    }

    public record Resultado(String nome, String naTransacao, int rodadas, int conflitos, int vendas, int ingressos,
                            Map<String, Integer> recusas, int multiAgregado, List<Compra> gravadas, int meias) {
    }

    public static Resultado rodar(Candidato cand, List<Compra> pedidos, int porRodada) {
        Deque<Compra> fila = new ArrayDeque<>(pedidos);
        Projecao projecao = new Projecao();
        List<Compra> gravadas = new ArrayList<>();
        Map<String, Integer> recusas = new TreeMap<>();
        int rodadas = 0, conflitos = 0, multi = 0, ingressos = 0;
        while (!fila.isEmpty()) {
            rodadas++;
            List<Compra> lote = new ArrayList<>();
            while (lote.size() < porRodada && !fila.isEmpty()) {
                lote.add(fila.poll());
            }
            cand.fotografar();
            Projecao lida = projecao.copia();
            Set<String> gravadosNaRodada = new HashSet<>();
            List<Compra> perderam = new ArrayList<>();
            for (Compra c : lote) {
                Plano p;
                try {
                    p = cand.planejar(c, lida);
                } catch (RegraViolada r) {
                    recusas.merge(r.regra(), 1, Integer::sum);
                    continue;
                }
                if (!Collections.disjoint(p.agregados(), gravadosNaRodada)) {
                    conflitos++;                                   // versão velha: volta para a fila e relê
                    perderam.add(c);
                    continue;
                }
                p.gravar().run();
                gravadosNaRodada.addAll(p.agregados());
                gravadas.add(c);
                projecao.registrar(c);
                ingressos += c.qtd();
                if (p.agregados().size() > 1) {
                    multi++;
                }
            }
            for (int i = perderam.size() - 1; i >= 0; i--) {
                fila.addFirst(perderam.get(i));
            }
        }
        return new Resultado(cand.nome(), cand.naTransacao(), rodadas, conflitos, gravadas.size(), ingressos,
                recusas, multi, gravadas, projecao.meias());
    }

    /** Candidato A: um agregado, o show. */
    public static final class PorShow implements Candidato {
        private Show vivo = new Show(Carga.SETORES, Carga.cotaDeMeia());
        private Show foto;

        public String nome() { return "A · o show inteiro"; }
        public String naTransacao() { return "R1 R2 R3"; }
        public void fotografar() { foto = vivo.copia(); }
        public void cancelar(Compra c) { throw new UnsupportedOperationException("A não precisa compensar"); }

        public Plano planejar(Compra c, Projecao lida) {
            Show s = foto.copia();
            s.comprar(c);                                          // as três regras, na mesma transação
            return new Plano(Set.of("show"), () -> vivo = s);
        }
    }

    /** Candidato B: um agregado por setor; R2 e R3 consultam a projeção e são corrigidos depois. */
    public static final class PorSetor implements Candidato {
        private final Map<String, Setor> vivos = new LinkedHashMap<>();
        private final Map<String, Setor> foto = new LinkedHashMap<>();

        public PorSetor() {
            Carga.SETORES.forEach((n, cap) -> vivos.put(n, new Setor(n, cap)));
        }

        public String nome() { return "B · o setor"; }
        public String naTransacao() { return "R1"; }

        public void fotografar() {
            foto.clear();
            vivos.forEach((n, s) -> foto.put(n, s.copia()));
        }

        // <region servico-setor>
        public Plano planejar(Compra c, Projecao lida) {
            if (lida.porCpf(c.cpf()) + c.qtd() > Show.MAXIMO_POR_CPF)          // R2 pela projeção: pode estar atrasada
                throw new RegraViolada("R2", c.cpf() + " passaria de " + Show.MAXIMO_POR_CPF + " ingressos");
            if (lida.meias() + c.meias() > Carga.cotaDeMeia())                 // R3 também
                throw new RegraViolada("R3", "cota de meia-entrada esgotada");
            Setor s = foto.get(c.setor()).copia();
            s.comprar(c);                                                       // R1 dentro do agregado
            return new Plano(Set.of("setor:" + c.setor()), () -> vivos.put(c.setor(), s));
        }
        // </region>

        public void cancelar(Compra c) {
            vivos.get(c.setor()).cancelar(c);
        }
    }

    /** Candidato C: um agregado por ingresso; comprar vários é mexer em vários. */
    public static final class PorIngresso implements Candidato {
        private final Map<String, Ingresso> vivos = new LinkedHashMap<>();
        private final Map<String, Ingresso> foto = new LinkedHashMap<>();
        private final Map<Integer, List<String>> daCompra = new java.util.HashMap<>();

        public PorIngresso() {
            Carga.SETORES.forEach((n, cap) -> {
                for (int i = 1; i <= cap; i++) {
                    String id = n + "#" + i;
                    vivos.put(id, new Ingresso(id, n));
                }
            });
        }

        public String nome() { return "C · o ingresso"; }
        public String naTransacao() { return "R1 R4"; }

        public void fotografar() {
            foto.clear();
            vivos.forEach((id, i) -> foto.put(id, i.copia()));
        }

        public Plano planejar(Compra c, Projecao lida) {
            if (lida.porCpf(c.cpf()) + c.qtd() > Show.MAXIMO_POR_CPF)
                throw new RegraViolada("R2", c.cpf() + " passaria de " + Show.MAXIMO_POR_CPF + " ingressos");
            if (lida.meias() + c.meias() > Carga.cotaDeMeia())
                throw new RegraViolada("R3", "cota de meia-entrada esgotada");
            List<Ingresso> livres = foto.values().stream().filter(i -> i.setor().equals(c.setor()) && i.livre()).toList();
            if (livres.size() < c.qtd())
                throw new RegraViolada("R1", "setor " + c.setor() + " sem lugar para " + c.qtd());
            int inicio = (c.n() * 7) % livres.size();                           // cada pedido escolhe a partir de um ponto
            List<Ingresso> escolhidos = new ArrayList<>();
            for (int k = 0; k < c.qtd(); k++) {
                Ingresso i = livres.get((inicio + k) % livres.size()).copia();
                i.vender(c.cpf(), k < c.meias());
                escolhidos.add(i);
            }
            Set<String> ids = new HashSet<>();
            escolhidos.forEach(i -> ids.add(i.id()));
            return new Plano(ids, () -> {
                escolhidos.forEach(i -> vivos.put(i.id(), i));
                daCompra.put(c.n(), escolhidos.stream().map(Ingresso::id).toList());
            });
        }

        public void cancelar(Compra c) {
            for (String id : daCompra.getOrDefault(c.n(), List.of())) {
                vivos.put(id, new Ingresso(id, c.setor()));
            }
        }
    }

    private Simulacao() {
    }
}
