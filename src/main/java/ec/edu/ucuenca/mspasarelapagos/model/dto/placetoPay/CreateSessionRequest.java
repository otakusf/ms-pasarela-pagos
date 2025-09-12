package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSessionRequest {

    @NotNull(message = "La información del pago es obligatoria")
    @Valid
    private PaymentRequest payment;

    @NotBlank(message = "El returnUrl es obligatorio")
    private String returnUrl;

    @NotNull(message = "El id de la orden de pago es obligatorio")
    private Long idPaymentOrder;
}
