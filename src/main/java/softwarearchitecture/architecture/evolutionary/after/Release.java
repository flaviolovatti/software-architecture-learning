package softwarearchitecture.architecture.evolutionary.after;

import java.util.List;

/** Uma release do sistema: a versão e o conjunto de pacotes com suas dependências naquele momento. */
public record Release(String versao, List<Pacote> pacotes) {
}
