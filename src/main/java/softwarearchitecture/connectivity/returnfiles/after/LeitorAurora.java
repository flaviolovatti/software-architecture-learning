package softwarearchitecture.connectivity.returnfiles.after;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Layout CSV do Aurora: {@code H;AURORA;data}, {@code D;nsu;conta;código;valor} e {@code T;quantidade;total}. */
public final class LeitorAurora implements LeitorDeArquivo {

    private final Map<String, Registro.Natureza> codigos = new HashMap<>(Map.of(
            "CRED", Registro.Natureza.CREDITO,
            "DEV", Registro.Natureza.DEVOLUCAO));

    @Override
    public String banco() {
        return "Aurora";
    }

    @Override
    public Leitura ler(String nomeDoArquivo, String conteudo) {
        Leitura leitura = new Leitura();
        int numero = 0;
        for (String linha : conteudo.lines().toList()) {
            numero++;
            String[] c = linha.split(";");
            switch (c[0]) {
                case "H" -> leitura.cabecalho();
                case "D" -> {
                    leitura.detalhe(centavos(c[4]));
                    Optional<Registro> r = traduzir(linha);
                    if (r.isPresent()) {
                        leitura.registro(r.get());
                    } else {
                        leitura.quarentena(new LinhaEmQuarentena(banco(), nomeDoArquivo, numero, linha, "código " + c[3] + " sem tradução"));
                    }
                }
                case "T" -> leitura.trailer(Integer.parseInt(c[1]), centavos(c[2]));
                default -> leitura.quarentena(new LinhaEmQuarentena(banco(), nomeDoArquivo, numero, linha, "tipo de linha desconhecido"));
            }
        }
        return leitura;
    }

    @Override
    public Optional<Registro> traduzir(String linha) {
        String[] c = linha.split(";");
        Registro.Natureza natureza = codigos.get(c[3]);
        if (natureza == null) {
            return Optional.empty();
        }
        return Optional.of(new Registro(banco(), Long.parseLong(c[1]), c[2], centavos(c[4]), natureza));
    }

    @Override
    public void aprender(String codigo, Registro.Natureza natureza) {
        codigos.put(codigo, natureza);
    }

    private static long centavos(String reais) {
        return new BigDecimal(reais).movePointRight(2).longValueExact();
    }
}
