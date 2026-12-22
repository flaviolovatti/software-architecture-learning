package softwarearchitecture.connectivity.simulator;

import java.util.Map;

/** Uma requisição HTTP simplificada: cabeçalhos e corpo. */
public record RequisicaoHttp(Map<String, String> cabecalhos, String corpo) {

    public String cabecalho(String nome) {
        return cabecalhos.get(nome);
    }
}
