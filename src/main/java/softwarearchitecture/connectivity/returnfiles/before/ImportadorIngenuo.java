package softwarearchitecture.connectivity.returnfiles.before;

import softwarearchitecture.connectivity.returnfiles.Contas;
import softwarearchitecture.connectivity.simulator.Arquivo;
import softwarearchitecture.connectivity.simulator.CaixaPostal;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Antes: lê os arquivos de retorno do Boreal linha a linha e credita na hora. O nome identifica o arquivo,
 * e o arquivo só é marcado como importado no fim. Não confere o trailer.
 */
public final class ImportadorIngenuo {

    private final Contas contas;
    private final Set<String> importados = new HashSet<>();
    private final Set<String> codigos = new HashSet<>(Set.of("06", "09"));

    public ImportadorIngenuo(Contas contas) {
        this.contas = contas;
    }

    /** A correção que o time faz quando descobre um código novo: passar a aceitá-lo como crédito. */
    public void aceitarCodigo(String codigo) {
        codigos.add(codigo);
    }

    // <region before>
    public List<String> varrer(CaixaPostal caixa) {
        List<String> ocorrencias = new ArrayList<>();
        for (Arquivo arquivo : caixa.listar()) {
            if (importados.contains(arquivo.nome())) {
                continue;                                         // o nome identifica o arquivo
            }
            int creditadas = 0;
            try {
                for (String linha : arquivo.conteudo().lines().toList()) {
                    if (!linha.startsWith("1")) {
                        continue;                                 // pula cabeçalho e trailer
                    }
                    long nsu = Long.parseLong(linha.substring(1, 9));
                    String conta = linha.substring(9, 19).trim();
                    String codigo = linha.substring(19, 21);
                    long centavos = Long.parseLong(linha.substring(21, 34));
                    if (!codigos.contains(codigo)) {
                        throw new IllegalStateException("código desconhecido: " + codigo);
                    }
                    contas.creditar(conta, centavos, "Boreal:" + nsu);   // o NSU vai só para o histórico
                    creditadas++;
                }
                importados.add(arquivo.nome());                   // só marca no fim
                ocorrencias.add(arquivo.nome() + ": " + creditadas + " linhas creditadas");
            } catch (RuntimeException e) {                        // registra e segue para o próximo arquivo
                ocorrencias.add(arquivo.nome() + ": erro (" + e.getMessage() + ") depois de "
                        + creditadas + " linhas creditadas; tenta de novo na próxima varredura");
            }
        }
        return ocorrencias;
    }
    // </region>
}
