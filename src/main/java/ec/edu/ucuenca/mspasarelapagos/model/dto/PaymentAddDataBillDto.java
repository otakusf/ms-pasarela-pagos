package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class dto object payment add data bill for when create a payment
 * @author mayra.llanos
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentAddDataBillDto {
    /**
     * Id payment
     */
    @NotNull(message = "THE ID PAYMENT IS REQUIRED")
    private Long idPayment;
    /**
     * bill data id
     */
    @NotNull(message = "THE BILL DATA ID IS REQUIRED")
    private Long billDataId;
}
