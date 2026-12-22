package softwarearchitecture.connectivity.returnfiles.after;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Layout posicional do Boreal: tipo (1), NSU (2–9), conta (10–19), código (20–21), valor em centavos (22–34). */
public final class LeitorBoreal implements LeitorDeArquivo {

    private final Map<String, Registro.Natureza> codigos = new HashMap<>(Map.of(
            "06", Registro.Natureza.CREDITO,
            "09", Registro.Natureza.DEVOLUCAO));

    @Override
    public String banco() {
        return "Boreal";
    }

    // <region leitor>
    @Override
    public Leitura ler(String nomeDoArquivo, String conteudo) {
        Leitura leitura = new Leitura();
        int numero = 0;
        for (String linha : conteudo.lines().toList()) {
            numero++;
            switch (linha.isEmpty() ? ' ' : linha.charAt(0)) {
                case '0' -> leitura.cabecalho();
                case '1' -> {
                    leitura.detalhe(Long.parseLong(linha.substring(21, 34)));     // conta para o trailer
                    Optional<Registro> r = traduzir(linha);
                    if (r.isPresent()) {
                        leitura.registro(r.get());
                    } else {                                                     // não para o arquivo
                        leitura.quarentena(new LinhaEmQuarentena(banco(), nomeDoArquivo, numero, linha,
                                "código " + linha.substring(19, 21) + " sem tradução"));
                    }
                }
                case '9' -> leitura.trailer(Integer.parseInt(linha.substring(1, 7)), Long.parseLong(linha.substring(7, 22)));
                default -> leitura.quarentena(new LinhaEmQuarentena(banco(), nomeDoArquivo, numero, linha, "tipo de linha desconhecido"));
            }
        }
        return leitura;
    }

    @Override
    public Optional<Registro> traduzir(String linha) {
        Registro.Natureza natureza = codigos.get(linha.substring(19, 21));
        if (natureza == null) {
            return Optional.empty();
        }
        return Optional.of(new Registro(banco(), Long.parseLong(linha.substring(1, 9)), linha.substring(9, 19).trim(),
                Long.parseLong(linha.substring(21, 34)), natureza));
    }
    // </region>

    @Override
    public void aprender(String codigo, Registro.Natureza natureza) {
        codigos.put(codigo, natureza);
    }
}
