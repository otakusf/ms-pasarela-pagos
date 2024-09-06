package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMin;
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
    @NotNull(message = "THE IDENTIFICATION PERSON IS REQUIRED")
    private String identification;
    @NotNull(message = "THE ID PLATAFORM PAY IS REQUIRED")
    private Long plataformPayId;
    @NotNull(message = "THE ID ORIGIN IS REQUIRED")
    private Long originId;
    @NotNull(message = "THE ORIGINAL AMOUNT IS REQUIRED")
    @DecimalMin(value = "0.00",message = "THE ORIGINAL AMOUNT LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 6, fraction = 2,message = "THE ORIGINAL AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal originalAmount;
    @NotNull(message = "THE HOURS VIGENT IS REQUIRED")
    @Digits(integer = 2, fraction = 0, message = "THE HOUR VIGENT MUST BE INTEGER")
    private int hourVigent;
}
