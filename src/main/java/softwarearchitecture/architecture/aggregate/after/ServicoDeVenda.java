package softwarearchitecture.architecture.aggregate.after;

import java.util.function.Consumer;

/** Serviço de aplicação: carrega o agregado, pede para ele agir, grava e publica. Não tem regra de negócio. */
public final class ServicoDeVenda {

    private final RepositorioDeEventos repositorio;
    private final Consumer<EventoDeDominio> publicador;

    public ServicoDeVenda(RepositorioDeEventos repositorio, Consumer<EventoDeDominio> publicador) {
        this.repositorio = repositorio;
        this.publicador = publicador;
    }

    // <region service>
    public void comprar(String eventoId, String comprador, int quantidade, Runnable entreLeituraEGravacao) {
        Runnable passo = entreLeituraEGravacao;
        for (int tentativa = 1; ; tentativa++) {
            Evento evento = repositorio.buscar(eventoId);                     // lê, já com a versão
            evento.comprar(new Quantidade(quantidade), comprador);            // a regra roda no agregado
            passo.run();                                                      // (outra pessoa compra aqui, na 1ª tentativa)
            passo = () -> { };
            try {
                repositorio.salvar(evento).forEach(publicador);               // grava e só então publica
                return;
            } catch (ConflitoDeVersao e) {
                if (tentativa == 3) throw e;                                  // 2ª leitura já vê o estado novo
            }
        }
    }
    // </region>
}
