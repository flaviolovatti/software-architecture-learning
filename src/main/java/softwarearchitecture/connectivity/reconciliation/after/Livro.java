package softwarearchitecture.connectivity.reconciliation.after;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Depois: cada transferência nasce pendente e só vira efetivada quando aparece no extrato do banco.
 * Dois saldos: o efetivado (o que o banco confirmou) e o disponível (o efetivado menos o que está a caminho).
 */
public final class Livro {

    public enum Estado {
        PENDENTE,
        EFETIVADA,
        ESTORNADA
    }

    private final Map<String, Long> depositos = new TreeMap<>();
    private final Map<String, Transferencia> transferencias = new LinkedHashMap<>();
    private final Map<String, Estado> estados = new LinkedHashMap<>();
    private final Map<String, String> motivosDoEstorno = new LinkedHashMap<>();
    private final Map<String, Integer> execucoesAMais = new LinkedHashMap<>();
    private long tarifasPagas;

    public void abrir(String cliente, long centavos) {
        depositos.merge(cliente, centavos, Long::sum);
    }

    // <region livro>
    public void registrarEnvio(Transferencia t) {
        transferencias.putIfAbsent(t.referencia(), t);
        estados.putIfAbsent(t.referencia(), Estado.PENDENTE);    // a caminho: reserva, não debita
    }

    public void efetivar(String referencia) {
        mudar(referencia, Estado.PENDENTE, Estado.EFETIVADA);
    }

    /** Devolvida pelo banco de destino, ou confirmada como nunca executada: o dinheiro volta ao cliente. */
    public void estornar(String referencia, String motivo) {
        estados.put(referencia, Estado.ESTORNADA);
        motivosDoEstorno.put(referencia, motivo);
    }

    /** O que o banco já confirmou. */
    public long saldoEfetivado(String cliente) {
        return depositos.getOrDefault(cliente, 0L) - soma(cliente, Estado.EFETIVADA);
    }

    /** O que o cliente pode usar: o efetivado menos o que está a caminho. */
    public long saldoDisponivel(String cliente) {
        return saldoEfetivado(cliente) - soma(cliente, Estado.PENDENTE);
    }
    // </region>

    /** O banco executou esta transferência mais uma vez: a cópia é da plataforma recuperar, não do cliente pagar. */
    public void registrarExecucaoAMais(String referencia) {
        execucoesAMais.merge(referencia, 1, Integer::sum);
    }

    /** O banco devolveu uma cópia: some uma execução a mais, se havia. */
    public boolean resolverExecucaoAMais(String referencia) {
        Integer n = execucoesAMais.get(referencia);
        if (n == null) {
            return false;
        }
        if (n == 1) {
            execucoesAMais.remove(referencia);
        } else {
            execucoesAMais.put(referencia, n - 1);
        }
        return true;
    }

    /** Quanto o banco pagou a mais e ainda não devolveu. */
    public long aRecuperarDoBanco() {
        return execucoesAMais.entrySet().stream().mapToLong(e -> e.getValue() * transferencias.get(e.getKey()).centavos()).sum();
    }

    public void lancarTarifa(long centavos) {
        tarifasPagas += centavos;
    }

    public long tarifasPagas() {
        return tarifasPagas;
    }

    public Optional<Transferencia> buscar(String referencia) {
        return Optional.ofNullable(transferencias.get(referencia));
    }

    public Estado estado(String referencia) {
        return estados.get(referencia);
    }

    public List<Transferencia> pendentes() {
        return transferencias.values().stream().filter(t -> estados.get(t.referencia()) == Estado.PENDENTE).toList();
    }

    public List<String> clientes() {
        return List.copyOf(depositos.keySet());
    }

    private void mudar(String referencia, Estado de, Estado para) {
        if (estados.get(referencia) != de) {
            throw new IllegalStateException(referencia + " está " + estados.get(referencia) + ", não " + de);
        }
        estados.put(referencia, para);
    }

    private long soma(String cliente, Estado estado) {
        return transferencias.values().stream()
                .filter(t -> t.cliente().equals(cliente) && estados.get(t.referencia()) == estado)
                .mapToLong(Transferencia::centavos).sum();
    }
}
