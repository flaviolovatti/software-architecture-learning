package softwarearchitecture.architecture.adr.after;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Checa o registro de decisões como se fosse código: cada regra é um teste que roda a cada mudança.
 * R1: decisão aceita declara ao menos um atributo de qualidade.
 * R2: decisão substituída aponta para um registro que existe.
 * R3: a cadeia de substituições não tem ciclo.
 * R4: uma decisão só é substituída por outra já aceita, nunca por uma proposta.
 * R5: toda decisão compara ao menos duas alternativas.
 */
public final class Governanca {

    private Governanca() {
    }

    public static List<Violacao> verificar(List<Decisao> decisoes) {
        Map<Integer, Decisao> porNumero = decisoes.stream().collect(Collectors.toMap(Decisao::numero, Function.identity()));
        List<Violacao> out = new ArrayList<>();
        for (Decisao d : decisoes) {
            if (d.estado() == Decisao.Estado.ACEITA && d.atributosDeQualidade().isEmpty()) {
                out.add(new Violacao(d.numero(), "R1", "aceita sem atributo de qualidade declarado"));
            }
            if (d.estado() == Decisao.Estado.SUBSTITUIDA) {
                Optional<Integer> alvo = d.substituidaPor();
                if (alvo.isEmpty() || !porNumero.containsKey(alvo.get())) {
                    out.add(new Violacao(d.numero(), "R2", "substituída por um registro que não existe"));
                } else {
                    Decisao sucessora = porNumero.get(alvo.get());
                    if (d.estado() == Decisao.Estado.SUBSTITUIDA && sucessora.estado() == Decisao.Estado.PROPOSTA) {
                        out.add(new Violacao(d.numero(), "R4", "substituída por uma decisão ainda proposta, não aceita: " + sucessora.numero()));
                    }
                    if (temCiclo(d.numero(), porNumero)) {
                        out.add(new Violacao(d.numero(), "R3", "a cadeia de substituições volta para ela mesma"));
                    }
                }
            }
            if (d.alternativas().size() < 2) {
                out.add(new Violacao(d.numero(), "R5", "menos de duas alternativas comparadas"));
            }
        }
        return out;
    }

    private static boolean temCiclo(int inicio, Map<Integer, Decisao> porNumero) {
        Set<Integer> visitados = new HashSet<>();
        Optional<Integer> atual = Optional.of(inicio);
        while (atual.isPresent()) {
            if (!visitados.add(atual.get())) return true;
            Decisao d = porNumero.get(atual.get());
            if (d == null || d.substituidaPor().isEmpty()) return false;
            atual = d.substituidaPor();
        }
        return false;
    }
}
