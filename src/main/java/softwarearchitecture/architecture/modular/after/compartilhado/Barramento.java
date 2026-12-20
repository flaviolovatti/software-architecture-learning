package softwarearchitecture.architecture.modular.after.compartilhado;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Núcleo compartilhado, mínimo: publicar e assinar fatos tipados, dentro do mesmo processo. */
public final class Barramento {

    private record Assinatura<T>(Class<T> tipo, Consumer<T> acao) {
        @SuppressWarnings("unchecked")
        void entregar(Object fato) {
            if (tipo.isInstance(fato)) acao.accept((T) fato);
        }
    }

    private final List<Assinatura<?>> assinaturas = new ArrayList<>();

    public <T> void assinar(Class<T> tipo, Consumer<T> acao) {
        assinaturas.add(new Assinatura<>(tipo, acao));
    }

    public void publicar(Object fato) {
        assinaturas.forEach(a -> a.entregar(fato));
    }
}
