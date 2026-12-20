package softwarearchitecture.testing.mutation.after;

public final class Frete {

    private Frete() {
    }

    // <mutar>
    public static long calcular(int pesoGramas, boolean expresso) {
        long base = pesoGramas <= 500 ? 1200 : 1900;
        if (pesoGramas > 5000) base += 800;
        return expresso ? base * 2 : base;
    }
    // </mutar>
}
