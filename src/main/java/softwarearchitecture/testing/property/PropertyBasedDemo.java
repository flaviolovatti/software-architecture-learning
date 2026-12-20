package softwarearchitecture.testing.property;

import softwarearchitecture.common.Console;
import softwarearchitecture.testing.property.after.Geradores;
import softwarearchitecture.testing.property.after.Geradores.Par;
import softwarearchitecture.testing.property.after.Mesclar;
import softwarearchitecture.testing.property.after.MiniTesteProp;
import softwarearchitecture.testing.property.after.Propriedade;
import softwarearchitecture.testing.property.after.Propriedade.Resultado;
import softwarearchitecture.testing.property.after.Propriedades;
import softwarearchitecture.testing.property.before.MesclarComBug;

import java.util.List;

/**
 * Property-based testing. Cenário: juntar duas listas ordenadas (o merge do merge sort).
 * Quatro cenários: testes por exemplo que passam, a propriedade que acha o bug, o código corrigido
 * e a falha reproduzida pela semente.
 */
public final class PropertyBasedDemo {

    private static final long SEMENTE = 42;

    public static void main(String[] args) {
        cenario1PorExemplo();
        cenario2PropriedadeAchaOBug();
        cenario3Corrigido();
        cenario4Semente();
    }

    private static void cenario1PorExemplo() {
        Console.title("1. Três testes por exemplo, todos verdes");
        MiniTesteProp.exemplo("[1,3] + [2,4]", MesclarComBug.mesclar(List.of(1, 3), List.of(2, 4)), List.of(1, 2, 3, 4));
        MiniTesteProp.exemplo("[] + [5]", MesclarComBug.mesclar(List.of(), List.of(5)), List.of(5));
        MiniTesteProp.exemplo("[1,2,3] + [7,8]", MesclarComBug.mesclar(List.of(1, 2, 3), List.of(7, 8)), List.of(1, 2, 3, 7, 8));
        Console.say("os exemplos escolhidos tinham valores distintos, que é justamente o caso em que o bug não aparece.");
    }

    private static void cenario2PropriedadeAchaOBug() {
        Console.title("2. A propriedade: o resultado é a união ordenada, para qualquer entrada");
        var gerador = Geradores.par(Geradores.listaOrdenada(12, 30));
        Resultado<Par> r = Propriedade.verificar(gerador, Propriedades.doMerge(MesclarComBug::mesclar), 1000, SEMENTE);
        imprimir(r);
    }

    private static void cenario3Corrigido() {
        Console.title("3. Com a correção, a mesma propriedade passa em mil casos");
        var gerador = Geradores.par(Geradores.listaOrdenada(12, 30));
        Resultado<Par> r = Propriedade.verificar(gerador, Propriedades.doMerge(Mesclar::mesclar), 1000, SEMENTE);
        imprimir(r);
    }

    private static void cenario4Semente() {
        Console.title("4. A falha se reproduz: mesma semente, mesmo contraexemplo");
        var gerador = Geradores.par(Geradores.listaOrdenada(12, 30));
        Resultado<Par> a = Propriedade.verificar(gerador, Propriedades.doMerge(MesclarComBug::mesclar), 1000, SEMENTE);
        Resultado<Par> b = Propriedade.verificar(gerador, Propriedades.doMerge(MesclarComBug::mesclar), 1000, SEMENTE);
        Console.say("execução 1: %s", a.contraexemploMinimo());
        Console.say("execução 2: %s", b.contraexemploMinimo());
        Console.say("iguais = %s (para investigar, rode com a semente %d impressa na falha)", a.contraexemploMinimo().equals(b.contraexemploMinimo()), SEMENTE);
    }

    private static void imprimir(Resultado<Par> r) {
        if (r.passou()) {
            Console.say("✓ valeu em %d casos gerados (semente %d)", r.casosRodados(), r.semente());
            return;
        }
        Console.say("✗ falhou no caso %d (semente %d)", r.casosRodados(), r.semente());
        Console.say("caso que falhou:   %s", r.primeiroContraexemplo());
        Console.say("depois de encolher (%d passos): %s", r.passosDeEncolhimento(), r.contraexemploMinimo());
        Console.say("motivo: %s", r.motivo());
    }
}
