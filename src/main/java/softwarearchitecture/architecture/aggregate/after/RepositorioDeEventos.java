package softwarearchitecture.architecture.aggregate.after;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Um repositório por agregado. Guarda a versão e recusa gravações baseadas numa leitura velha. */
public final class RepositorioDeEventos {

    private final Map<String, Evento> tabela = new HashMap<>();
    private final Map<String, Integer> versoes = new HashMap<>();

    public void cadastrar(Evento e) {
        tabela.put(e.id(), e.reconstituir(0));
        versoes.put(e.id(), 0);
    }

    public Evento buscar(String id) {
        return tabela.get(id).reconstituir(versoes.get(id));        // cada leitura devolve um objeto novo
    }

    // <region repo>
    /** Grava só se ninguém gravou antes; devolve os fatos para publicar depois do commit. */
    public List<EventoDeDominio> salvar(Evento e) {
        if (versoes.get(e.id()) != e.versaoLida()) throw new ConflitoDeVersao(e.id());
        int nova = e.versaoLida() + 1;
        List<EventoDeDominio> fatos = e.retirarEventos();
        tabela.put(e.id(), e.reconstituir(nova));
        versoes.put(e.id(), nova);
        return fatos;
    }
    // </region>
}
