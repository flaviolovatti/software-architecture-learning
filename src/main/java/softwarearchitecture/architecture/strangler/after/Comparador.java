package softwarearchitecture.architecture.strangler.after;

// <region comparator>
/** Compara a resposta do legado com a do novo, separando diferença de formato de diferença de comportamento. */
public final class Comparador {

    public enum Veredito { IGUAL, COSMETICA, DIFERENTE }

    private Comparador() {
    }

    public static Veredito comparar(Resposta legado, Resposta novo) {
        if (legado.equals(novo)) return Veredito.IGUAL;
        if (legado.status() == novo.status() && normalizar(legado.corpo()).equals(normalizar(novo.corpo()))) return Veredito.COSMETICA;
        return Veredito.DIFERENTE;
    }

    /** "R$ 32,50" e "32.50" são o mesmo preço: tira o símbolo e troca a vírgula pelo ponto. */
    static String normalizar(String corpo) {
        return corpo.replace("R$ ", "").replace(',', '.').trim();
    }
}
// </region>
