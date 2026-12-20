package softwarearchitecture.architecture.modular;

import softwarearchitecture.architecture.modular.after.catalogo.CatalogoModulo;
import softwarearchitecture.architecture.modular.after.catalogo.api.CatalogoApi;
import softwarearchitecture.architecture.modular.after.catalogo.api.CursoResumo;
import softwarearchitecture.architecture.modular.after.certificados.CertificadosModulo;
import softwarearchitecture.architecture.modular.after.compartilhado.Barramento;
import softwarearchitecture.architecture.modular.after.matricula.MatriculaModulo;
import softwarearchitecture.architecture.modular.after.matricula.api.MatriculaApi;
import softwarearchitecture.architecture.modular.after.notificacoes.NotificacoesModulo;
import softwarearchitecture.architecture.modular.after.relatorios.RelatorioApressado;
import softwarearchitecture.architecture.modular.before.catalogo.Curso;
import softwarearchitecture.architecture.modular.before.catalogo.CursoRepo;
import softwarearchitecture.architecture.modular.before.certificados.CertificadoGerador;
import softwarearchitecture.architecture.modular.before.matricula.MatriculaServico;
import softwarearchitecture.architecture.modular.before.notificacoes.NotificacaoSender;
import softwarearchitecture.common.Console;

import java.util.Optional;

/**
 * Monolito modular: módulos com fronteira imposta no código, ainda no mesmo processo.
 * Cenário: plataforma de cursos com catálogo, matrícula, certificados e notificações.
 */
public final class ModularMonolithDemo {

    private static final String ANTES = "softwarearchitecture.architecture.modular.before.";
    private static final String DEPOIS = "softwarearchitecture.architecture.modular.after.";

    public static void main(String[] args) {
        cenario1BolaDeLama();
        cenario2Modulos();
        cenario3VerificadorPegaAtalho();
        cenario4ExtrairModulo();
    }

    private static void cenario1BolaDeLama() {
        Console.title("1. Antes: todo módulo chama as entranhas dos outros, e há ciclo");
        CursoRepo cursos = new CursoRepo();
        cursos.salvar(new Curso("java", "Java 21 na prática", 40));
        NotificacaoSender notificacoes = new NotificacaoSender();
        CertificadoGerador certificados = new CertificadoGerador(notificacoes);
        MatriculaServico matriculas = new MatriculaServico(cursos, certificados);
        certificados.ligar(matriculas);
        notificacoes.ligar(matriculas);
        matriculas.concluir("Ana", "java");
        Console.say("funciona: %s | %s", certificados.emitidos, notificacoes.enviadas);

        var v = new VerificadorDeModulos(ANTES).examinar(MatriculaServico.class, CertificadoGerador.class, NotificacaoSender.class, CursoRepo.class);
        Console.say("dependências entre módulos: %s", v.dependencias());
        Console.say("ciclo: %s", v.ciclo());
        v.violacoes().forEach(x -> Console.say("fronteira violada: %s", x));
    }

    private static void cenario2Modulos() {
        Console.title("2. Depois: módulos falam por API e por fatos; nenhum conhece a implementação do outro");
        Barramento barramento = new Barramento();
        CatalogoApi catalogo = CatalogoModulo.criar();
        MatriculaApi matricula = MatriculaModulo.criar(catalogo, barramento);
        CertificadosModulo certificados = CertificadosModulo.criar(barramento);
        NotificacoesModulo notificacoes = NotificacoesModulo.criar(barramento);

        matricula.matricular("Ana", "java");
        matricula.concluir("Ana", "java");
        Console.say("certificados: %s", certificados.emitidos());
        Console.say("notificações: %s", notificacoes.enviadas());
        try {
            matricula.concluir("Bruno", "java");
        } catch (IllegalStateException e) {
            Console.say("regra do módulo Matrícula: %s", e.getMessage());
        }
    }

    private static void cenario3VerificadorPegaAtalho() {
        Console.title("3. O verificador de fronteiras: o que o compilador não impede, o teste impede");
        var limpo = new VerificadorDeModulos(DEPOIS).examinar(
                softwarearchitecture.architecture.modular.after.certificados.CertificadosModulo.class,
                softwarearchitecture.architecture.modular.after.notificacoes.NotificacoesModulo.class,
                MatriculaModulo.class);
        Console.say("módulos sem atalhos: violações = %s, ciclo = %s", limpo.violacoes(), limpo.ciclo());
        var comAtalho = new VerificadorDeModulos(DEPOIS).examinar(RelatorioApressado.class, MatriculaModulo.class);
        Console.say("módulo que usa MatriculaModulo em vez de MatriculaApi: %s", comAtalho.violacoes());
        Console.say("(o verificador lê o bytecode, então enxerga até o que só aparece dentro de um método.)");
    }

    private static void cenario4ExtrairModulo() {
        Console.title("4. Extrair um módulo vira trocar uma implementação da API");
        // Um catálogo "remoto": implementa a mesma CatalogoApi, mas por trás vai buscar em outro serviço.
        CatalogoApi remoto = id -> id.equals("java")
                ? Optional.of(new CursoResumo("java", "Java 21 na prática (via HTTP)", 40)) : Optional.empty();
        Barramento barramento = new Barramento();
        MatriculaApi matricula = MatriculaModulo.criar(remoto, barramento);
        CertificadosModulo certificados = CertificadosModulo.criar(barramento);
        matricula.matricular("Carla", "java");
        matricula.concluir("Carla", "java");
        Console.say("a Matrícula não mudou uma linha; certificado: %s", certificados.emitidos());
    }

    private ModularMonolithDemo() {
    }
}
