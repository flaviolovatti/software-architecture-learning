package softwarearchitecture.architecture.slices.after.ocupacao;

import softwarearchitecture.architecture.slices.Reserva;
import softwarearchitecture.architecture.slices.after.Reservas;

/**
 * O mesmo pedido de mudança, feito onde a organização em fatias manda fazer: na fatia da ocupação, que é a única
 * que pediu. Na vida real, é a mesma classe editada; aqui, uma subclasse, para as duas versões conviverem na demo.
 */
public final class OcupacaoComNoShow extends OcupacaoDoMes {

    public OcupacaoComNoShow(Reservas reservas) {
        super(reservas);
    }

    // <region mudanca-after>
    @Override
    protected boolean conta(Reserva r) {
        return !r.cancelada() || r.noShow();                           // + no-show, só neste relatório
    }
    // </region>
}
