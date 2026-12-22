package softwarearchitecture.architecture.slices;

import softwarearchitecture.architecture.slices.Especificacao.Resultado;
import softwarearchitecture.architecture.slices.after.Reservas;
import softwarearchitecture.architecture.slices.after.Rotas;
import softwarearchitecture.architecture.slices.after.agenda.AgendaDoDia;
import softwarearchitecture.architecture.slices.after.cancelar.Cancelar;
import softwarearchitecture.architecture.slices.after.ocupacao.OcupacaoComNoShow;
import softwarearchitecture.architecture.slices.after.ocupacao.OcupacaoDoMes;
import softwarearchitecture.architecture.slices.after.remarcar.Remarcar;
import softwarearchitecture.architecture.slices.after.reservar.Reservar;
import softwarearchitecture.architecture.slices.before.controller.ReservaController;
import softwarearchitecture.architecture.slices.before.mapper.ReservaMapper;
import softwarearchitecture.architecture.slices.before.mudanca.ReservaServiceComNoShow;
import softwarearchitecture.architecture.slices.before.repository.ReservaRepository;
import softwarearchitecture.architecture.slices.before.service.ReservaService;
import softwarearchitecture.common.Console;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Exemplo 21: a mesma API de reservas de sala, com cinco funcionalidades, organizada de duas formas. Antes, em
 * camadas: controller, service, repository, DTO e mapper, compartilhados por todas. Depois, em fatias verticais:
 * uma pasta por funcionalidade, com o pedido, a regra e a consulta dela. O domínio é o mesmo nas duas.
 */
public final class FatiasDemo {

    private static final String BASE = "softwarearchitecture.architecture.slices.";

    public static void main(String[] args) {
        Console.title("21 · Vertical Slice Architecture");

        Alcance camadas = new Alcance(BASE + "before");
        Alcance fatias = new Alcance(BASE + "after");
        Map<String, Set<String>> antes = new LinkedHashMap<>();
        for (String f : List.of("reservar", "remarcar", "cancelar", "agenda", "ocupação")) {
            antes.put(f, camadas.de(ReservaController.class));                // as cinco entram pelo mesmo controller
        }
        Map<String, Set<String>> depois = new LinkedHashMap<>();
        depois.put("reservar", fatias.de(Reservar.class));
        depois.put("remarcar", fatias.de(Remarcar.class));
        depois.put("cancelar", fatias.de(Cancelar.class));
        depois.put("agenda", fatias.de(AgendaDoDia.class));
        depois.put("ocupação", fatias.de(OcupacaoDoMes.class));

        Console.section("1. Onde mora cada funcionalidade");
        say("os arquivos que cada funcionalidade atravessa, seguindo o bytecode a partir da entrada dela");
        System.out.println();
        say(String.format("%-10s %-27s %s", "", "em camadas", "em fatias"));
        for (String f : antes.keySet()) {
            say(String.format("%-10s %-27s %s", f,
                    antes.get(f).size() + " arquivos, " + metodos(camadas, antes.get(f)) + " métodos",
                    depois.get(f).size() + " arquivos, " + metodos(fatias, depois.get(f)) + " métodos: " + String.join(", ", depois.get(f))));
        }
        System.out.println();
        say("em camadas, as cinco atravessam os mesmos arquivos: " + String.join(", ", antes.get("reservar")));
        say("em fatias, o único arquivo que todas atravessam é " + String.join(", ", emTodas(depois))
                + ", que só lê e grava; o domínio (Reserva) é o mesmo nas duas organizações");

        Console.section("2. O pedido de mudança: a ocupação passa a contar o no-show");
        say("uma reserva cancelada com menos de 24 horas segurou a sala e ninguém usou: o relatório de ocupação deve contá-la");
        System.out.println();
        say("em camadas, a ocupação lê ReservaService.ativas(), então a mudança é ali: uma linha");
        say("  o arquivo mudado é atravessado por: " + String.join(", ", quemAtravessa(antes, "service/ReservaService")));
        mostrar(Especificacao.rodar(comNovo(), () -> camadas(true)));
        System.out.println();
        say("em fatias, a ocupação tem a sua própria definição do que conta, então a mudança é ali: uma linha");
        say("  o arquivo mudado é atravessado por: " + String.join(", ", quemAtravessa(depois, "ocupacao/OcupacaoDoMes")));
        mostrar(Especificacao.rodar(comNovo(), () -> fatiasCom(true)));
        System.out.println();
        say("antes da mudança, as duas passam nos 11 testes: "
                + passaram(Especificacao.rodar(Especificacao.TESTES, () -> camadas(false))) + " e "
                + passaram(Especificacao.rodar(Especificacao.TESTES, () -> fatiasCom(false))));
        say("em camadas, \"ativas\" servia a quatro funcionalidades com um significado só; mudar para uma mudou para todas");

        Console.section("3. O preço: a regra de \"o que conta\" em vários lugares");
        Set<String> todasCamadas = new TreeSet<>(antes.get("reservar"));
        Set<String> todasFatias = new TreeSet<>();
        depois.values().forEach(todasFatias::addAll);
        say("as classes que perguntam à Reserva se ela foi cancelada (Reserva e \"cancelada\" no bytecode):");
        say("  em camadas: " + String.join(", ", camadas.mencionam(todasCamadas, "cancelada")) + " (o mapper só copia o campo para o DTO)");
        say("  em fatias:  " + String.join(", ", fatias.mencionam(todasFatias, "cancelada")));
        System.out.println();
        say("se a regra mudar para todas (\"reserva pendente de aprovação não bloqueia a sala\"), em camadas é um lugar;");
        say("em fatias, são as quatro que decidem o que conta, e esquecer uma é o defeito. A defesa: o que vale para todas vai");
        say("para o domínio, como Reserva.validar e Reserva.noShow; a fatia guarda só o que é dela");
    }

    private static List<Especificacao.Teste> comNovo() {
        List<Especificacao.Teste> t = new ArrayList<>(Especificacao.TESTES);
        t.add(Especificacao.NO_SHOW);
        return t;
    }

    private static Aplicacao camadas(boolean comMudanca) {
        ReservaRepository repo = new ReservaRepository(new Banco());
        ReservaMapper mapper = new ReservaMapper();
        return new ReservaController(comMudanca ? new ReservaServiceComNoShow(repo, mapper) : new ReservaService(repo, mapper));
    }

    private static Aplicacao fatiasCom(boolean comMudanca) {
        Reservas r = new Reservas(new Banco());
        return new Rotas(new Reservar(r), new Remarcar(r), new Cancelar(r), new AgendaDoDia(r),
                comMudanca ? new OcupacaoComNoShow(r) : new OcupacaoDoMes(r));
    }

    private static void mostrar(List<Resultado> rs) {
        long falhas = rs.stream().filter(r -> !r.passou()).count();
        say(String.format("  %d de %d testes passam", rs.size() - falhas, rs.size()));
        rs.stream().filter(r -> !r.passou() || r.teste() == Especificacao.NO_SHOW).forEach(r ->
                say(String.format("    %s %-9s %s", r.passou() ? "✓" : "✗", r.teste().funcionalidade(), r.teste().nome())));
    }

    private static String passaram(List<Resultado> rs) {
        return rs.stream().filter(Resultado::passou).count() + " de " + rs.size();
    }

    private static int metodos(Alcance a, Set<String> arquivos) {
        return arquivos.stream().mapToInt(a::metodos).sum();
    }

    private static List<String> quemAtravessa(Map<String, Set<String>> mapa, String arquivo) {
        return mapa.entrySet().stream().filter(e -> e.getValue().contains(arquivo)).map(Map.Entry::getKey).toList();
    }

    private static Set<String> emTodas(Map<String, Set<String>> mapa) {
        Set<String> comum = null;
        for (Set<String> s : mapa.values()) {
            if (comum == null) {
                comum = new TreeSet<>(s);
            } else {
                comum.retainAll(s);
            }
        }
        return comum;
    }

    private static void say(String texto) {
        System.out.println("  " + texto);
    }
}
