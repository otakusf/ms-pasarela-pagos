package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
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
    @Min(value = 0, message = "THE PLATAFORM PAY ID MUST BE NUMBER POSITIVE")
    //@Digits(integer = 12, fraction = 0, message = "THE PLATAFORM PAY ID MUST BE INTEGER")
    //@Pattern(regexp = "^[0-9]+$", message = "El código de ubicación debe ser un número entero")
    private Long plataformPayId;
    @NotNull(message = "THE ID ORIGIN IS REQUIRED")
    @Min(value = 0, message = "THE ORIGIN ID MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE ORIGIN ID MUST BE INTEGER")
    private Long originId;
    @NotNull(message = "THE COURSE ID IS REQUIRED")
    @Min(value = 0, message = "THE COURSE ID MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE COURSE ID MUST BE INTEGER")
    private Long courseId;
    @NotNull(message = "THE ORIGINAL AMOUNT IS REQUIRED")
    @DecimalMin(value = "0.00",message = "THE ORIGINAL AMOUNT LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2,message = "THE ORIGINAL AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal originalAmount;
    @NotNull(message = "THE HOURS VIGENT IS REQUIRED")
    @Digits(integer = 12, fraction = 2, message = "THE HOUR VIGENT MUST BE INTEGER")
    @DecimalMin(value = "0.00",message = "THE HOUR VIGENT MUST BE NUMBER POSITIVE")
    private int hourVigent;
}
