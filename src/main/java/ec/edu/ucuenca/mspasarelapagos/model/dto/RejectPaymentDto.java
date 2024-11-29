package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Class dto object reject payment dto
 * @author mayra.llanos
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
public class RejectPaymentDto {
    /**
     * Id payment
     */
    @NotNull(message = "ID PAYMENT IS REQUIRED")
    private Long idPayment;
    /**
     * Observation by reject payment
     */
    private String observation;
}
