package softwarearchitecture.architecture.modular.after.catalogo;

import softwarearchitecture.architecture.modular.after.catalogo.api.CatalogoApi;
import softwarearchitecture.architecture.modular.after.catalogo.api.CursoResumo;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Ponto de montagem do módulo: o único tipo público fora de api/. O resto é invisível para o compilador. */
public final class CatalogoModulo {

    private CatalogoModulo() {
    }

    public static CatalogoApi criar() {
        CatalogoImpl impl = new CatalogoImpl();
        impl.cadastrar(new CursoResumo("java", "Java 21 na prática", 40));
        impl.cadastrar(new CursoResumo("sql", "SQL para quem programa", 24));
        return impl;
    }
}

/** Detalhe do módulo (package-private): outro módulo não consegue nem escrever o nome desta classe. */
final class CatalogoImpl implements CatalogoApi {
    private final Map<String, CursoResumo> cursos = new HashMap<>();

    void cadastrar(CursoResumo c) {
        cursos.put(c.id(), c);
    }

    @Override
    public Optional<CursoResumo> curso(String id) {
        return Optional.ofNullable(cursos.get(id));
    }
}
