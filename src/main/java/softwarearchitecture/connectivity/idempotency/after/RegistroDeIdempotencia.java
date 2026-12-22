package softwarearchitecture.connectivity.idempotency.after;

import java.util.HashMap;
import java.util.Map;

/**
 * A chave de idempotência que o cliente manda em cada requisição, e o que ela já produziu.
 * Num banco de dados, {@link #reservar} é um INSERT com restrição de unicidade na chave: atômico por construção.
 */
public final class RegistroDeIdempotencia {

    /** O resultado de tentar usar uma chave. */
    public sealed interface Reserva {
        /** Primeira vez: a referência nasce aqui e vale para todas as tentativas daqui em diante. */
        record Nova(String referencia) implements Reserva {
        }

        /** A primeira requisição com esta chave ainda não terminou. */
        record EmAndamento() implements Reserva {
        }

        /** Já terminou: devolve-se a mesma resposta, sem falar com o banco. */
        record Repetida(Resposta resposta) implements Reserva {
        }

        /** A mesma chave com um pedido diferente: é erro de quem chamou, não uma repetição. */
        record ChaveReutilizada() implements Reserva {
        }
    }

    private record Registro(String impressao, String referencia, Resposta resposta) {
    }

    private final Map<String, Registro> registros = new HashMap<>();

    // <region registro>
    public Reserva reservar(String chave, String impressao) {
        Registro r = registros.get(chave);
        if (r == null) {
            String referencia = "TRF-" + (registros.size() + 1);    // gerada uma vez, guardada do nosso lado
            registros.put(chave, new Registro(impressao, referencia, null));
            return new Reserva.Nova(referencia);
        }
        if (!r.impressao().equals(impressao)) {
            return new Reserva.ChaveReutilizada();
        }
        if (r.resposta() == null) {
            return new Reserva.EmAndamento();
        }
        return new Reserva.Repetida(r.resposta());
    }

    /** Grava a resposta da chave. Chamado de novo quando uma DESCONHECIDA é resolvida. */
    public void concluir(String chave, Resposta resposta) {
        registros.computeIfPresent(chave, (k, r) -> new Registro(r.impressao(), r.referencia(), resposta));
    }
    // </region>
}
