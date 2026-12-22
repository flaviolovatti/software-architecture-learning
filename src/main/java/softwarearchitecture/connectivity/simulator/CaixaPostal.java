package softwarearchitecture.connectivity.simulator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A caixa postal onde o banco deixa os arquivos, como um diretório SFTP. Um arquivo com o mesmo nome substitui o
 * anterior, e quem lista a caixa vê o que está lá naquele momento, inclusive um arquivo que ainda está sendo gravado.
 */
public final class CaixaPostal {

    private final Map<String, Arquivo> arquivos = new LinkedHashMap<>();

    public void depositar(Arquivo arquivo) {
        arquivos.put(arquivo.nome(), arquivo);
    }

    public List<Arquivo> listar() {
        return List.copyOf(arquivos.values());
    }
}
