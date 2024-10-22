package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentAddDataBillDto {
    @NotNull(message = "THE ID PAYMENT IS REQUIRED")
    private Long idPayment;
    @NotNull(message = "THE BILL DATA ID IS REQUIRED")
    private Long billDataId;
}
