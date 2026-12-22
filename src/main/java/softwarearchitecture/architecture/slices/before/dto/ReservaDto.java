package softwarearchitecture.architecture.slices.before.dto;

import java.time.LocalDateTime;

/** O formato que sai do service para o controller, usado por todas as funcionalidades. */
public record ReservaDto(long id, String sala, String pessoa, LocalDateTime inicio, LocalDateTime fim, boolean cancelada) {
}
