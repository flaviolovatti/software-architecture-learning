package softwarearchitecture.architecture.aggregate.after;

import softwarearchitecture.architecture.aggregate.RegraViolada;

import java.time.LocalDateTime;

/**
 * Candidato C: cada ingresso é um agregado. A capacidade vira o número de ingressos que existem, e a regra
 * de um ingresso só (R4, prazo de reembolso) mora aqui sem disputar com ninguém. Comprar 3 juntos, porém,
 * passa a mexer em 3 agregados.
 */
public final class Ingresso {

    private final String id;
    private final String setor;
    private String cpf;
    private boolean meia;

    public Ingresso(String id, String setor) {
        this.id = id;
        this.setor = setor;
    }

    // <region ingresso>
    public void vender(String cpf, boolean meia) {
        if (this.cpf != null)
            throw new RegraViolada("R1", "ingresso " + id + " já vendido");
        this.cpf = cpf;
        this.meia = meia;
    }

    public void reembolsar(LocalDateTime agora, LocalDateTime inicioDoShow) {
        if (agora.isAfter(inicioDoShow.minusHours(48)))
            throw new RegraViolada("R4", "reembolso só até 48 h antes do show");
        this.cpf = null;
        this.meia = false;
    }
    // </region>

    public String id() {
        return id;
    }

    public String setor() {
        return setor;
    }

    public boolean livre() {
        return cpf == null;
    }

    public boolean meia() {
        return meia;
    }

    public Ingresso copia() {
        Ingresso i = new Ingresso(id, setor);
        i.cpf = cpf;
        i.meia = meia;
        return i;
    }
}
