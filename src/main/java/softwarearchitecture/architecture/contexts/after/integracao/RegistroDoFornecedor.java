package softwarearchitecture.architecture.contexts.after.integracao;

/** O formato do arquivo do fornecedor, do jeito que ele manda, com os nomes e códigos dele. */
public record RegistroDoFornecedor(String isbn13, String ti, String au, int pubStatus, String sinopseTxt) {
}
