package softwarearchitecture.connectivity.consent.after;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Os dados lidos do banco, guardados pelo consentimento que permitiu a leitura. Acabou o consentimento, acabam os dados. */
public final class DadosDoCliente {

    private final Map<String, Map<Permissao, String>> porConsentimento = new HashMap<>();

    public void guardar(String consentimento, Permissao permissao, String dado) {
        porConsentimento.computeIfAbsent(consentimento, k -> new EnumMap<>(Permissao.class)).put(permissao, dado);
    }

    public void apagar(String consentimento) {
        porConsentimento.remove(consentimento);
    }

    public Optional<String> exibir(String consentimento, Permissao permissao) {
        return Optional.ofNullable(porConsentimento.getOrDefault(consentimento, Map.of()).get(permissao));
    }

    public boolean tem(String consentimento) {
        return porConsentimento.containsKey(consentimento);
    }
}
