package ec.edu.ucuenca.mspasarelapagos.model.domain;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
@AllArgsConstructor
public class PaymentStatus{

    private Long idPaymentStatus;
    @NotNull(message = "THE STATUS NAME IS REQUIRED")
    private String statusName;
}
