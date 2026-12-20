package softwarearchitecture.architecture.fitness.before;

import java.util.List;

/** As regras de arquitetura do time, como existem hoje: um documento e a memória de quem revisa. */
public final class RevisaoManual {

    // <region before>
    /** O que a pessoa revisando o pull request consegue enxergar no diff, lendo com pressa numa sexta-feira. */
    public static final List<String> REGRAS_NO_WIKI = List.of(
            "classes com até 500 linhas",
            "dependências só apontam para dentro",
            "o que é API pública não some sem aviso",
            "p95 de latência abaixo de 200 ms",
            "sem dependência circular entre pacotes");

    /** A revisão pega o que salta aos olhos no diff: o tamanho de um arquivo novo. O resto precisa de contexto. */
    public static List<String> oQueARevisaoPega(List<String> regrasQuebradas) {
        return regrasQuebradas.stream().filter(r -> r.startsWith("classes com até")).toList();
    }
    // </region>

    private RevisaoManual() {
    }
}
