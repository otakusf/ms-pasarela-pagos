package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
@AllArgsConstructor
public class PaymentStatusDto{

    private Long idPaymentStatus;
    @NotNull(message = "THE STATUS NAME IS REQUIRED")
    private String statusName;
}
