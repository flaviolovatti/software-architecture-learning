package softwarearchitecture.architecture.strangler.before;

import softwarearchitecture.architecture.strangler.after.Requisicao;
import softwarearchitecture.architecture.strangler.after.Resposta;
import softwarearchitecture.architecture.strangler.after.Sistema;

/** A reescrita total: no dia D, todo mundo passa para o sistema novo de uma vez. */
public final class VirandoAChave implements Sistema {

    private Sistema ativo;

    public VirandoAChave(Sistema legado) {
        this.ativo = legado;
    }

    // <region before>
    /** Uma chave só: antes é tudo legado, depois é tudo novo. Não há meio-termo nem volta barata. */
    public void virar(Sistema novo) {
        this.ativo = novo;
    }

    @Override
    public Resposta atender(Requisicao requisicao) {
        return ativo.atender(requisicao);
    }
    // </region>
}
