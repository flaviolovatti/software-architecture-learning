package softwarearchitecture.architecture.aggregate;

import softwarearchitecture.architecture.aggregate.after.Evento;
import softwarearchitecture.architecture.aggregate.after.EventoDeDominio;
import softwarearchitecture.architecture.aggregate.after.Quantidade;
import softwarearchitecture.architecture.aggregate.after.RepositorioDeEventos;
import softwarearchitecture.architecture.aggregate.after.ServicoDeVenda;
import softwarearchitecture.architecture.aggregate.before.EventoAnemico;
import softwarearchitecture.architecture.aggregate.before.ServicoDeVendaAnemico;
import softwarearchitecture.common.Console;

import java.util.ArrayList;
import java.util.List;

/**
 * DDD tático: agregado, objeto de valor e evento de domínio.
 * Cenário: venda de ingressos com capacidade limitada. Quatro cenários: a venda em duplicidade, a mesma situação
 * com o agregado, as invariantes dentro do objeto e os eventos de domínio.
 */
public final class AggregateDemo {

    public static void main(String[] args) {
        cenario1ModeloAnemico();
        cenario2Agregado();
        cenario3Invariantes();
        cenario4Eventos();
    }

    private static void cenario1ModeloAnemico() {
        Console.title("1. Modelo anêmico: dois compradores, restam 2 ingressos, vendem-se 4");
        ServicoDeVendaAnemico servico = new ServicoDeVendaAnemico();
        servico.cadastrar(new EventoAnemico("show", 100, 98));
        // Ana lê (restam 2) e, antes de gravar, Bruno compra 2 e grava. Depois Ana grava por cima.
        int[] entregues = {0};
        servico.comprar("show", 2, () -> {
            servico.comprar("show", 2, () -> { });
            entregues[0] += 2;                                           // Bruno recebeu 2 ingressos
        });
        entregues[0] += 2;                                               // Ana recebeu 2 ingressos
        EventoAnemico fim = servico.ler("show");
        Console.say("ingressos entregues: %d → de fato %d vendidos para capacidade %d", entregues[0], 98 + entregues[0], fim.getCapacidade());
        Console.say("o contador do banco diz %d: a gravação da Ana sobrescreveu a do Bruno e ninguém recebeu erro.", fim.getVendidos());
    }

    private static void cenario2Agregado() {
        Console.title("2. Agregado com versão: o mesmo cruzamento termina de forma segura");
        RepositorioDeEventos repo = new RepositorioDeEventos();
        repo.cadastrar(Evento.novo("show", 100, 97));
        List<String> log = new ArrayList<>();
        ServicoDeVenda servico = new ServicoDeVenda(repo, e -> log.add(EventoDeDominio.descrever(e)));
        // Ana e Bruno leem com 97 vendidos; Bruno compra 3 e grava primeiro: esgota.
        try {
            servico.comprar("show", "Ana", 2, () -> servico.comprar("show", "Bruno", 3, () -> { }));
        } catch (IllegalStateException e) {
            Console.say("Ana tentou gravar com leitura velha, o conflito foi detectado e ela releu: %s", e.getMessage());
        }
        Evento fim = repo.buscar("show");
        Console.say("vendidos = %d de %d", fim.vendidos(), fim.capacidade());
        log.forEach(l -> Console.say("fato publicado: %s", l));
    }

    private static void cenario3Invariantes() {
        Console.title("3. As regras moram no objeto: não há caminho para o estado inválido");
        try {
            new Quantidade(5);
        } catch (IllegalArgumentException e) {
            Console.say("Quantidade(5) → %s", e.getMessage());
        }
        Evento e = Evento.novo("peça", 10, 8);
        try {
            e.comprar(new Quantidade(3), "Carla");
        } catch (IllegalStateException ex) {
            Console.say("comprar 3 com 8 de 10 → %s", ex.getMessage());
        }
        e.comprar(new Quantidade(2), "Carla");
        Console.say("comprar 2 → vendidos = %d de %d (setVendidos não existe, só comprar)", e.vendidos(), e.capacidade());
    }

    private static void cenario4Eventos() {
        Console.title("4. Eventos de domínio: o agregado conta o que aconteceu, quem quiser reage");
        RepositorioDeEventos repo = new RepositorioDeEventos();
        repo.cadastrar(Evento.novo("peça", 4, 0));
        List<EventoDeDominio> publicados = new ArrayList<>();
        ServicoDeVenda servico = new ServicoDeVenda(repo, publicados::add);
        servico.comprar("peça", "Davi", 3, () -> { });
        servico.comprar("peça", "Eva", 1, () -> { });
        publicados.forEach(f -> Console.say("%-60s %s", EventoDeDominio.descrever(f), f));
    }

    private AggregateDemo() {
    }
}
