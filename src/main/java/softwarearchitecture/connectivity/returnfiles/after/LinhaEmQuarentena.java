package softwarearchitecture.connectivity.returnfiles.after;

/** Uma linha que a plataforma não sabe interpretar: fica guardada, como chegou, até alguém decidir o que ela é. */
public record LinhaEmQuarentena(String banco, String arquivo, int numero, String linha, String motivo) {

    public String chave() {
        return banco + ":" + linha;
    }
}
