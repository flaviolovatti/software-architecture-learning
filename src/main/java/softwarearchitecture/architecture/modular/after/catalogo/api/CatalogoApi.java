package softwarearchitecture.architecture.modular.after.catalogo.api;

import java.util.Optional;

/** A porta do módulo Catálogo. Quem precisar de cursos depende só disto. */
public interface CatalogoApi {
    Optional<CursoResumo> curso(String id);
}
