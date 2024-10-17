package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDto {
    private Long idPayment;
    @NotNull(message = "THE PUBLIC ID IS REQUIRED")
    private String publicCode;
    @NotNull(message = "THE ID PERSON IS REQUIRED")
    private String idPerson;
    @NotNull(message = "THE IDENTIFICATION PERSON IS REQUIRED")
    private String identification;
    @NotNull(message = "THE ID PAYMENT STATUS IS REQUIRED")
    private PaymentStatusDto paymentStatus;
    @NotNull(message = "THE ID PLATAFORM PAY IS REQUIRED")
    private PlataformPayDto plataformPay;
    @NotNull(message = "THE ID ORIGIN IS REQUIRED")
    private OriginDto origin;
    @NotNull(message = "THE ID COURSE IS REQUIRED")
    private Long courseId;
    @NotNull(message = "THE ORIGINAL AMOUNT IS REQUIRED")
    @DecimalMin(value = "0.00", message = "THE ORIGINAL AMOUNT MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2, message = "THE ORIGINAL AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal originalAmount;
    @DecimalMin(value = "0.00", message = "THE TOTAL DISCOUNT AMOUNT LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2, message = "THE TOTAL DISCOUNT AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal totalDiscountAmount;
    @DecimalMin(value = "0.00", message = "THE TOTAL AMOUNT  MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2, message = "THE TOTAL AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal totalAmount;
    @Future(message = "THE DATE(VALID) MUST BE GREATER THAN TODAY")
    private LocalDateTime vigent;
    private String imageId;
}
