package softwarearchitecture.connectivity.statemachine.before;

import softwarearchitecture.connectivity.simulator.MensagemDoBanco;

/** O retorno dos bancos e as regras que leem esse retorno. */
public class ServicoLegado {

    // <region before>
    /** Cada conector grava o código do banco do jeito que veio. A última mensagem ganha. */
    public void registrarRetorno(TransferenciaLegada t, MensagemDoBanco m) {
        t.status = m.codigo();
    }

    /** E o resto do sistema decide em cima do texto, banco por banco, em vários lugares. */
    public boolean concluida(TransferenciaLegada t) {
        return t.status.equals("ACSC") || t.status.equals("OK") || t.status.equals("01");
    }

    public boolean rejeitada(TransferenciaLegada t) {
        return t.status.equals("RJCT") || t.status.equals("ERRO") || t.status.equals("09");
    }

    public boolean devolvida(TransferenciaLegada t) {
        return t.status.equals("RTRN") || t.status.equals("02") || t.status.equals("04");
    }

    /** O que o cliente vê no app. */
    public String situacaoNaTela(TransferenciaLegada t) {
        if (concluida(t)) return "concluída: o dinheiro chegou";
        if (rejeitada(t)) return "falhou: botão Reenviar";
        if (devolvida(t)) return "devolvida";
        return "em andamento";                 // tudo o que não se reconhece cai aqui, em silêncio
    }
    // </region>
}
