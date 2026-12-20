package softwarearchitecture.testing.contract;

import softwarearchitecture.common.Console;
import softwarearchitecture.testing.contract.after.Consumidores;
import softwarearchitecture.testing.contract.after.Contrato;
import softwarearchitecture.testing.contract.after.Provedor;
import softwarearchitecture.testing.contract.after.Simulado;
import softwarearchitecture.testing.contract.after.Verificador;
import softwarearchitecture.testing.contract.before.PagamentosV1ESuaMudanca;

import java.util.List;
import java.util.Map;

/**
 * Consumer-driven contract testing. Cenário: o serviço de Pagamentos e dois consumidores, Loja e Contabilidade.
 * Quatro cenários: a mudança que derruba o consumidor em produção, o contrato que a impede no pipeline,
 * a mudança compatível que o contrato libera e o consumidor testado contra um simulado gerado do contrato.
 */
public final class ContractTestingDemo {

    private static final List<Contrato> CONTRATOS = List.of(Consumidores.LOJA, Consumidores.CONTABILIDADE);

    public static void main(String[] args) {
        cenario1SemContrato();
        cenario2Quebra();
        cenario3Compativel();
        cenario4Simulado();
    }

    private static void cenario1SemContrato() {
        Console.title("1. Sem contrato: a mudança passa nos testes do provedor e quebra a Loja em produção");
        Console.say("Loja lê a v1:        status = %s", Consumidores.statusNaLoja(PagamentosV1ESuaMudanca.respostaV1()));
        try {
            Consumidores.statusNaLoja(PagamentosV1ESuaMudanca.respostaOrganizada());
        } catch (IllegalStateException e) {
            Console.say("Loja lê a organizada: ✗ %s", e.getMessage());
        }
        Console.say("o provedor só descobre quando o suporte avisa.");
    }

    private static void cenario2Quebra() {
        Console.title("2. Com contrato: o pipeline do provedor barra a mudança antes de ir ao ar");
        mostrarContratos();
        Console.section("Candidata: renomeia status para situacao e remove a taxa");
        verificarTodos(Provedor.renomeiaEMexeNaTaxa());
        Console.section("Candidata: troca o tipo de valor.centavos para texto");
        verificarTodos(Provedor.mudaOTipo());
    }

    private static void cenario3Compativel() {
        Console.title("3. O contrato também libera: acrescentar e remover o que ninguém usa");
        Console.say("a candidata acrescenta 'metodo' e apaga 'detalhesInternos', que nenhum contrato cita.");
        verificarTodos(Provedor.compativel());
    }

    private static void cenario4Simulado() {
        Console.title("4. O consumidor testa contra um simulado gerado do próprio contrato");
        Map<String, Object> simulada = Simulado.respostaDo(Consumidores.LOJA);
        Console.say("resposta gerada: %s", simulada);
        Console.say("a Loja lê status = %s, sem o serviço de Pagamentos no ar.", Consumidores.statusNaLoja(simulada));
        Console.say("o mesmo contrato alimenta os dois lados: o simulado do consumidor e a verificação do provedor.");
    }

    private static void mostrarContratos() {
        for (Contrato c : CONTRATOS) {
            Console.say("%-13s precisa de %s", c.consumidor(), c.espera().stream().map(e -> e.caminho()).toList());
        }
    }

    private static void verificarTodos(Map<String, Object> resposta) {
        boolean tudoCerto = true;
        for (Contrato c : CONTRATOS) {
            List<String> quebras = Verificador.verificar(c, resposta);
            if (quebras.isEmpty()) {
                Console.say("✓ %s: contrato cumprido", c.consumidor());
            } else {
                tudoCerto = false;
                quebras.forEach(q -> Console.say("✗ %s", q));
            }
        }
        Console.say(tudoCerto ? "→ pode implantar" : "→ implantação bloqueada, e o time de Pagamentos sabe com quem falar");
    }
}
