package softwarearchitecture.architecture.modular.before.catalogo;

import java.util.HashMap;
import java.util.Map;

public class CursoRepo {
    private final Map<String, Curso> cursos = new HashMap<>();

    public void salvar(Curso c) {
        cursos.put(c.id(), c);
    }

    public Curso porId(String id) {
        return cursos.get(id);
    }
}
