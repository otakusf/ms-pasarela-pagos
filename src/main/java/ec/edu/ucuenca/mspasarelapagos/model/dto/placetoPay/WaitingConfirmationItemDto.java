package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WaitingConfirmationItemDto {
    private Long idPaymentOrder;
    private Long requestId;
    private String publicCode;

    // Estado en tu sistema antes/después
    private String previousStatus;
    private String newStatus;

    // Estado devuelto por PlaceToPay (APPROVED / REJECTED / PENDING / etc.)
    private String p2pStatus;

    // Acción aplicada en tu sistema: COMPLETED / REJECTED / NONE
    private String actionTaken;

    // Mensaje adicional o error
    private String message;
}