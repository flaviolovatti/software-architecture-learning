package softwarearchitecture.architecture.adr;

import softwarearchitecture.architecture.adr.after.Decisao;
import softwarearchitecture.architecture.adr.after.Governanca;
import softwarearchitecture.architecture.adr.after.Violacao;
import softwarearchitecture.common.Console;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static softwarearchitecture.architecture.adr.after.Decisao.Estado.ACEITA;
import static softwarearchitecture.architecture.adr.after.Decisao.Estado.PROPOSTA;
import static softwarearchitecture.architecture.adr.after.Decisao.Estado.SUBSTITUIDA;

/**
 * Architecture Decision Records: cada decisão vira um registro com contexto, alternativas e consequências.
 * O que faz a diferença é o registro ser checado: decisão aceita sem atributo, substituição quebrada ou por proposta, ciclo,
 * e alternativas que não foram comparadas aparecem como violação, não como lacuna que alguém descobre depois.
 */
public final class AdrDemo {

    public static void main(String[] args) {
        cenario1ComoTexto();
        cenario2Verificacao();
        cenario3Corrigido();
    }

    private static List<Decisao> registro() {
        return List.of(
                new Decisao(1, "Mensageria com fila gerenciada", ACEITA, Optional.empty(),
                        Set.of("disponibilidade", "custo operacional"), List.of("fila gerenciada", "broker próprio"),
                        "menos operação, dependência do provedor"),
                new Decisao(2, "Eventos de domínio no mesmo broker", ACEITA, Optional.empty(),
                        Set.of("ordem por chave"), List.of("broker único", "um broker por contexto"),
                        "um broker a operar"),
                new Decisao(3, "Broker do legado para pagamentos", SUBSTITUIDA, Optional.of(7),
                        Set.of("compatibilidade"), List.of("manter", "trocar"), "a troca depende do cronograma"),
                new Decisao(4, "Ordem de processamento por chave", SUBSTITUIDA, Optional.of(99),
                        Set.of("ordem"), List.of("particionar", "sequência global"), "aponta para um registro que não existe"),
                new Decisao(5, "Retries no consumidor", SUBSTITUIDA, Optional.of(6),
                        Set.of("latência"), List.of("no consumidor", "no broker"), "retries em dois lugares"),
                new Decisao(6, "Retries no broker", SUBSTITUIDA, Optional.of(5),
                        Set.of("latência"), List.of("no broker", "no consumidor"), "o registro 5 aponta para este, e este para o 5"),
                new Decisao(7, "Migrar pagamentos para o broker novo", PROPOSTA, Optional.empty(),
                        Set.of("custo"), List.of("migrar", "adiar"), "ainda em discussão"),
                new Decisao(8, "Usar fila local em produção", ACEITA, Optional.empty(),
                        Set.of("simplicidade"), List.of("única alternativa considerada"), "pouca justificativa"),
                new Decisao(9, "Formato de evento em JSON", ACEITA, Optional.empty(),
                        Set.of(), List.of("JSON", "Avro"), "sem atributo de qualidade declarado"));
    }

    private static void cenario1ComoTexto() {
        Console.title("1. Antes: as decisões numa wiki, sem nenhuma checagem");
        List<Decisao> decisoes = registro();
        Console.say("registros: %d (aceitas: %d, substituídas: %d, propostas: %d)", decisoes.size(),
                decisoes.stream().filter(d -> d.estado() == ACEITA).count(),
                decisoes.stream().filter(d -> d.estado() == SUBSTITUIDA).count(),
                decisoes.stream().filter(d -> d.estado() == PROPOSTA).count());
        Console.say("a wiki aceita tudo: o registro 4 aponta para o 99, que não existe, e ninguém percebe.");
        Console.say("o ciclo entre 5 e 6 só aparece quando alguém tenta seguir a cadeia à mão.");
    }

    private static void cenario2Verificacao() {
        Console.title("2. Depois: a governança checa o registro a cada mudança");
        List<Violacao> violacoes = Governanca.verificar(registro());
        Console.say("violações encontradas: %d", violacoes.size());
        violacoes.forEach(v -> Console.say("  · decisão %d · %s · %s", v.decisao(), v.regra(), v.detalhe()));
    }

    private static void cenario3Corrigido() {
        Console.title("3. Corrigido: cada violação virou uma correção no próprio registro");
        List<Decisao> corrigido = List.of(
                new Decisao(1, "Mensageria com fila gerenciada", ACEITA, Optional.empty(),
                        Set.of("disponibilidade", "custo operacional"), List.of("fila gerenciada", "broker próprio"), "dependência do provedor"),
                new Decisao(2, "Eventos de domínio no mesmo broker", ACEITA, Optional.empty(),
                        Set.of("ordem por chave"), List.of("broker único", "um broker por contexto"), "um broker a operar"),
                new Decisao(3, "Broker do legado para pagamentos", SUBSTITUIDA, Optional.of(7),
                        Set.of("compatibilidade"), List.of("manter", "trocar"), "substituída pela migração 7"),
                new Decisao(4, "Ordem de processamento por chave", ACEITA, Optional.empty(),
                        Set.of("ordem"), List.of("particionar", "sequência global"), "aceita: o registro 99 não era necessário"),
                new Decisao(5, "Retries no consumidor", ACEITA, Optional.empty(),
                        Set.of("latência"), List.of("no consumidor", "no broker"), "retries só no consumidor"),
                new Decisao(6, "Retries no broker", SUBSTITUIDA, Optional.of(5),
                        Set.of("latência"), List.of("no broker", "no consumidor"), "substituída pelo 5"),
                new Decisao(7, "Migrar pagamentos para o broker novo", ACEITA, Optional.empty(),
                        Set.of("custo"), List.of("migrar", "adiar"), "aceita após a revisão"),
                new Decisao(8, "Usar fila local em produção", SUBSTITUIDA, Optional.of(1),
                        Set.of("simplicidade"), List.of("fila gerenciada", "fila local"), "substituída pela decisão 1"),
                new Decisao(9, "Formato de evento em JSON", ACEITA, Optional.empty(),
                        Set.of("interoperabilidade"), List.of("JSON", "Avro"), "atributo declarado"));
        List<Violacao> violacoes = Governanca.verificar(corrigido);
        Console.say("violações depois da correção: %d", violacoes.size());
    }

    private AdrDemo() {
    }
}
