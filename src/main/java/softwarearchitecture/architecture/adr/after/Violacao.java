package softwarearchitecture.architecture.adr.after;

/** Uma regra de governança quebrada por uma decisão, com o motivo em texto para quem vai corrigir. */
public record Violacao(int decisao, String regra, String detalhe) {
}
