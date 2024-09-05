package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentCreateDto{
    private Long idPayment;
    @NotNull(message = "THE ID PERSON IS REQUIRED")
    private String identification;
    @NotNull(message = "THE ID PLATAFORM PAY IS REQUIRED")
    private Long plataformPayId;
    @NotNull(message = "THE ID ORIGIN IS REQUIRED")
    private Long originId;
    @NotNull(message = "THE ORIGINAL AMOUNT IS REQUIRED")
    @DecimalMax(value = "2",message = "THE ORIGINAL AMOUNT MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal originalAmount;
    @NotNull(message = "THE HOURS VIGENT IS REQUIRED")
    @Digits(integer = 2, fraction = 0, message = "THE HOUR VIGENT MUST BE INTEGER")
    private int hourVigent;
}
