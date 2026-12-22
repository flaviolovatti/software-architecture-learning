package softwarearchitecture.architecture.events;

import softwarearchitecture.architecture.events.Simulacao.Cenario;
import softwarearchitecture.architecture.events.Simulacao.Execucao;
import softwarearchitecture.architecture.events.Simulacao.Linha;
import softwarearchitecture.architecture.events.Simulacao.Queda;
import softwarearchitecture.architecture.events.after.SagaDoPedido;
import softwarearchitecture.architecture.events.before.Coreografia;
import softwarearchitecture.common.Console;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * Exemplo 20: o mesmo pedido (reservar, cobrar, despachar) ligado de duas formas. Antes, coreografia: cada serviço
 * reage ao evento do anterior. Depois, orquestração: uma saga no serviço de pedidos manda comandos, espera as
 * respostas e desfaz o que já foi feito quando um passo falha ou não responde.
 */
public final class EventosDemo {

    private static final long SEMENTE = 20;

    public static void main(String[] args) {
        Console.title("20 · Arquitetura orientada a eventos: coreografia e orquestração");

        Cenario normal = new Cenario(SEMENTE, 1000, true, null);
        Execucao antes = Simulacao.rodar(Coreografia::new, normal);
        Execucao depois = Simulacao.rodar(SagaDoPedido::new, normal);
        Execucao antesSemAtraso = Simulacao.rodar(Coreografia::new, new Cenario(SEMENTE, 1000, false, null));

        Console.section("1. 1.000 pedidos, a mesma loja, duas formas de ligar os serviços");
        say("mensagens chegam entre 1 e 4 s depois de publicadas; 10% dos cartões são recusados, 5% dos CEPs estão fora da área");
        say(String.format("estoque: %d produtos com %d unidades cada", Simulacao.PRODUTOS, Simulacao.UNIDADES));
        System.out.println();
        say(String.format("%-50s %13s %13s", "", "coreografia", "saga"));
        linha("pedidos despachados", antes, depois, Linha::despachado);
        linha("cancelados: esgotado", antes, depois, l -> "esgotado".equals(l.aviso()));
        linha("cancelados: cartão recusado", antes, depois, l -> "cartão recusado".equals(l.aviso()));
        linha("cancelados: CEP sem cobertura", antes, depois, l -> "CEP sem cobertura".equals(l.aviso()));
        linha("unidades presas a pedidos cancelados", antes, depois, Linha::estoquePreso);
        linha("clientes pagando por pedido não despachado", antes, depois, Linha::cobradoSemEntrega);
        linha("painel com o status errado no fim", antes, depois, Linha::painelErrado);
        System.out.println();
        say("a coreografia prende uma unidade a cada CEP recusado: quem pôs a entrega esqueceu de o estoque ouvir EntregaRecusada");
        say(String.format("e as unidades presas viram falta: %d pedidos a mais cancelados por esgotado, com o produto na prateleira",
                contar(antes, l -> "esgotado".equals(l.aviso())) - contar(depois, l -> "esgotado".equals(l.aviso()))));
        say(String.format("o painel erra porque mostra o último evento que chegou; sem atraso na rede, erra %d vezes, mas as unidades presas continuam %d",
                contar(antesSemAtraso, Linha::painelErrado), contar(antesSemAtraso, Linha::estoquePreso)));

        Console.section("2. \"Onde está o pedido?\": o que o serviço de pedidos sabe contar");
        Linha errada = antes.linhas().stream().filter(Linha::painelErrado).findFirst().orElseThrow();
        long id = errada.pedido().id();
        say(String.format("pedido %d: despachado de verdade, e o painel da coreografia diz \"%s\"", id, errada.painel()));
        System.out.println();
        say("coreografia, o painel do serviço de pedidos:");
        antes.fluxo().historia(id).forEach(s -> say("  " + s));
        System.out.println();
        say("coreografia, o que aconteceu (juntando os logs de Estoque, Pagamento, Entrega e Pedidos):");
        antes.broker().rastro(id).stream().filter(s -> !s.contains("Notificações")).forEach(s -> say("  " + s));
        System.out.println();
        say("saga, o mesmo pedido, contado pelo serviço de pedidos:");
        depois.fluxo().historia(id).forEach(s -> say("  " + s));
        Linha cep = depois.linhas().stream().filter(l -> "CEP sem cobertura".equals(l.aviso())).findFirst().orElseThrow();
        System.out.println();
        say(String.format("saga, o pedido %d, com CEP fora da área: a falha no último passo desfaz os dois anteriores", cep.pedido().id()));
        depois.fluxo().historia(cep.pedido().id()).forEach(s -> say("  " + s));

        Console.section("3. Quem conhece quem");
        say("cada linha: o serviço, e de quem são as mensagens que ele ouve (das assinaturas registradas no broker)");
        System.out.println();
        for (var e : List.of(Map.entry("coreografia", antes), Map.entry("saga", depois))) {
            say(e.getKey() + ":");
            mapa(e.getValue()).forEach((servico, deQuem) -> say(String.format("  %-14s ouve %s", servico, deQuem)));
            System.out.println();
        }
        say("para cobrar antes de reservar, precisa mudar quem ouve mensagens do estoque ou do pagamento:");
        say("  coreografia: " + String.join(", ", quemOuve(antes, Set.of("Estoque", "Pagamento"))));
        say("  saga:        " + String.join(", ", quemOuve(depois, Set.of("Estoque", "Pagamento"))));

        Console.section("4. O pagamento fica fora do ar do segundo 200 ao 320");
        say("as mensagens esperam por ele no broker e chegam quando ele volta; nada se perde");
        Cenario queda = new Cenario(SEMENTE, 1000, true, new Queda("Pagamento", 200, 320));
        Execucao qa = Simulacao.rodar(Coreografia::new, queda);
        Execucao qd = Simulacao.rodar(SagaDoPedido::new, queda);
        System.out.println();
        say(String.format("%-50s %13s %13s", "", "coreografia", "saga"));
        linha("pedidos despachados", qa, qd, Linha::despachado);
        linha("cancelados porque o pagamento não respondeu", qa, qd, l -> "o pagamento não respondeu".equals(l.aviso()));
        linha("clientes que esperaram mais de 60 s pelo resultado", qa, qd, l -> l.avisadoEm() - l.pedido().criadoEm() > 60);
        say(String.format("%-50s %11d s %11d s", "a maior espera de um cliente", maiorEspera(qa), maiorEspera(qd)));
        say(String.format("%-50s %13d %13d", "cobranças estornadas", qa.pagamento().estornos(), qd.pagamento().estornos()));
        linha("clientes pagando por pedido não despachado", qa, qd, Linha::cobradoSemEntrega);
        System.out.println();
        say("na coreografia, ninguém percebe: os pedidos ficam parados com o estoque reservado, e o cliente espera a volta");
        say("na saga, o prazo vence: 3 tentativas de 10 s, e ela desfaz e avisa. O custo: pedidos que dariam certo são cancelados");
        List<Linha> porPrazo = qd.linhas().stream().filter(l -> "o pagamento não respondeu".equals(l.aviso())).toList();
        long devolvidos = porPrazo.stream().filter(l -> qd.pagamento().devolvido(l.pedido().id())).count();
        say(String.format("e, dos %d cancelados pelo prazo, %d foram cobrados na volta e estornados em seguida; nos outros %d,",
                porPrazo.size(), devolvidos, porPrazo.size() - devolvidos));
        say("o estorno chegou antes da cobrança e a bloqueou. Nenhum cliente ficou pagando, mas alguns viram a cobrança e o estorno");
    }

    /** Como {@code Console.say}, sem tratar o texto como formato: ele tem "10%". */
    private static void say(String texto) {
        System.out.println("  " + texto);
    }

    private static int contar(Execucao e, Predicate<Linha> p) {
        return (int) e.linhas().stream().filter(p).count();
    }

    private static void linha(String rotulo, Execucao a, Execucao d, Predicate<Linha> p) {
        say(String.format("%-50s %13s %13s", rotulo, String.format("%,d", contar(a, p)).replace(',', '.'),
                String.format("%,d", contar(d, p)).replace(',', '.')));
    }

    private static long maiorEspera(Execucao e) {
        return e.linhas().stream().mapToLong(l -> l.avisadoEm() - l.pedido().criadoEm()).max().orElse(0);
    }

    private static Map<String, String> mapa(Execucao e) {
        Map<String, Set<String>> deQuem = new LinkedHashMap<>();
        for (Broker.Assinatura a : e.broker().assinaturas()) {
            Set<String> emissores = e.broker().emissores().getOrDefault(a.mensagem(), Set.of());
            deQuem.computeIfAbsent(a.servico(), k -> new LinkedHashSet<>()).addAll(emissores);
        }
        Map<String, String> texto = new TreeMap<>();
        deQuem.forEach((s, de) -> texto.put(s, de.isEmpty() ? "—" : String.join(", ", de)));
        return texto;
    }

    private static List<String> quemOuve(Execucao e, Set<String> de) {
        Set<String> quem = new LinkedHashSet<>();
        for (Broker.Assinatura a : e.broker().assinaturas()) {
            if (e.broker().emissores().getOrDefault(a.mensagem(), Set.of()).stream().anyMatch(de::contains)) {
                quem.add(a.servico());
            }
        }
        return new ArrayList<>(new java.util.TreeSet<>(quem));
    }
}
