package softwarearchitecture.connectivity.returnfiles.after;

import softwarearchitecture.connectivity.simulator.Arquivo;
import softwarearchitecture.connectivity.simulator.CaixaPostal;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Depois: um pipeline de filtros (Pipes and Filters). Conteúdo já visto → layout do banco → estrutura do arquivo
 * → um lançamento por vez, idempotente pelo NSU. Cada etapa pode recusar sem que as seguintes saibam.
 */
public final class Importador {

    private final LeitorDeArquivo leitor;
    private final RegistroDeLancamentos lancamentos;
    private final Set<String> importados = new HashSet<>();
    private final Map<String, LinhaEmQuarentena> quarentena = new LinkedHashMap<>();
    private final Map<String, String> tratados = new HashMap<>();

    public Importador(LeitorDeArquivo leitor, RegistroDeLancamentos lancamentos) {
        this.leitor = leitor;
        this.lancamentos = lancamentos;
    }

    /** Uma varredura da caixa postal. Um arquivo já tratado, com o mesmo nome e conteúdo, nem é relido. */
    public List<Relatorio> varrer(CaixaPostal caixa) {
        List<Relatorio> relatorios = new ArrayList<>();
        for (Arquivo arquivo : caixa.listar()) {
            String hash = sha256(arquivo.conteudo());
            if (hash.equals(tratados.get(arquivo.nome()))) {
                continue;
            }
            Relatorio r = importar(arquivo);
            if (r.situacao() != Relatorio.Situacao.RECUSADO) {
                tratados.put(arquivo.nome(), hash);
            }
            relatorios.add(r);
        }
        return relatorios;
    }

    // <region pipeline>
    public Relatorio importar(Arquivo arquivo) {
        String hash = sha256(arquivo.conteudo());
        if (importados.contains(hash)) {
            return Relatorio.repetido(arquivo.nome());                 // mesmo conteúdo, com qualquer nome
        }
        Leitura leitura = leitor.ler(arquivo.nome(), arquivo.conteudo());
        Optional<String> problema = leitura.problemaNaEstrutura();     // cabeçalho, trailer, contagem e soma
        if (problema.isPresent()) {
            return Relatorio.recusado(arquivo.nome(), problema.get()); // não marca: a próxima varredura tenta de novo
        }
        int aplicados = 0, jaAplicados = 0, conflitos = 0;
        for (Registro r : leitura.registros()) {
            switch (lancamentos.aplicar(r)) {                          // cada linha, uma transação
                case APLICADO -> aplicados++;
                case JA_APLICADO -> jaAplicados++;
                case CONFLITO -> conflitos++;
            }
        }
        leitura.linhasEmQuarentena().forEach(l -> quarentena.putIfAbsent(l.chave(), l));
        importados.add(hash);                                          // só depois de todas as linhas
        return new Relatorio(arquivo.nome(), Relatorio.Situacao.IMPORTADO, "",
                aplicados, jaAplicados, conflitos, leitura.linhasEmQuarentena().size());
    }
    // </region>

    // <region quarentena>
    /** Depois que o time ensina um código novo ao leitor, as linhas guardadas são aplicadas, pelo mesmo NSU. */
    public int reprocessarQuarentena() {
        int aplicados = 0;
        for (Iterator<LinhaEmQuarentena> it = quarentena.values().iterator(); it.hasNext(); ) {
            Optional<Registro> r = leitor.traduzir(it.next().linha());
            if (r.isPresent()) {
                if (lancamentos.aplicar(r.get()) == RegistroDeLancamentos.Efeito.APLICADO) {
                    aplicados++;
                }
                it.remove();
            }
        }
        return aplicados;
    }
    // </region>

    public List<LinhaEmQuarentena> quarentena() {
        return List.copyOf(quarentena.values());
    }

    public LeitorDeArquivo leitor() {
        return leitor;
    }

    static String sha256(String conteudo) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(conteudo.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
