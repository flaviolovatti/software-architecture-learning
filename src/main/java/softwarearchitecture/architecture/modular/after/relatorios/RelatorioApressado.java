package softwarearchitecture.architecture.modular.after.relatorios;

import softwarearchitecture.architecture.modular.after.catalogo.api.CatalogoApi;
import softwarearchitecture.architecture.modular.after.compartilhado.Barramento;
import softwarearchitecture.architecture.modular.after.matricula.MatriculaModulo;
import softwarearchitecture.architecture.modular.after.matricula.api.MatriculaApi;

/**
 * Um módulo novo que escolheu o atalho: usa o ponto de montagem da Matrícula, que é público, em vez da API.
 * Compila, mas o verificador de módulos acusa, porque só os tipos de api/ são o contrato do módulo.
 */
public final class RelatorioApressado {

    public MatriculaApi montarPorConta(CatalogoApi catalogo) {
        return MatriculaModulo.criar(catalogo, new Barramento());
    }
}
