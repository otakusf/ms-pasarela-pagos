package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentOrderCompleteDto {
    /**
     * id payment for a completa payment
     */
    @NotNull(message = "THE ID PAYMENT IS REQUIRED")
    private Long idPaymentOrder;
    /**
     * public code for a complete payment
     */
    private String publicCode;
}
