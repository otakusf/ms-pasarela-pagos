package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class dto object natural person
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentCompleteDto {
    /**
     * id payment for a completa payment
     */
    @NotNull(message = "THE ID PAYMENT IS REQUIRED")
    private Long idPayment;
    /**
     * public code for a complete payment
     */
    private String publicCode;
}
