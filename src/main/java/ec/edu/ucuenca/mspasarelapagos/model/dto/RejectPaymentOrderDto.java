package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@Builder
public class RejectPaymentOrderDto {
    /**
     * Id payment order
     */
    @NotNull(message = "ID PAYMENT ORDER IS REQUIRED")
    private Long idPaymentOrder;
    /**
     * Observation by reject payment
     */
    private String observation;
}
