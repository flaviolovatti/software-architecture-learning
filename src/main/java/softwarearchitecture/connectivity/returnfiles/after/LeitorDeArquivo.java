package softwarearchitecture.connectivity.returnfiles.after;

import java.util.Optional;

/** O filtro que conhece o layout de um banco. Trocar de banco é trocar o leitor; o resto do pipeline não muda. */
public interface LeitorDeArquivo {

    String banco();

    Leitura ler(String nomeDoArquivo, String conteudo);

    /** Uma linha de detalhe no modelo da plataforma, ou vazio se o código ainda não tem tradução. */
    Optional<Registro> traduzir(String linhaDeDetalhe);

    /** O time decidiu o que um código novo significa. */
    void aprender(String codigo, Registro.Natureza natureza);
}
