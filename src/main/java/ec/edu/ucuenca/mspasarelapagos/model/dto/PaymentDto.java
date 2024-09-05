package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMax;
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
public class PaymentDto{
    private Long idPayment;
    @NotNull(message = "THE ID PERSON IS REQUIRED")
    private String idPerson;
    @NotNull(message = "THE ID PAYMENT STATUS IS REQUIRED")
    private PaymentStatusDto paymentStatus;
    @NotNull(message = "THE ID PLATAFORM PAY IS REQUIRED")
    private PlataformPayDto plataformPay;
    @NotNull(message = "THE ID ORIGIN IS REQUIRED")
    private OriginDto origin;
    @NotNull(message = "THE ORIGINAL AMOUNT IS REQUIRED")
    @DecimalMax(value = "2",message = "THE ORIGINAL AMOUNT MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal originalAmount;
    @DecimalMax(value = "2",message = "THE TOTAL DISCOUNT AMOUNT MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal totalDiscountAmount;
    @DecimalMax(value = "2",message = "THE TOTAL AMOUNT MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal totalAmount;
    @Future(message = "THE DATE(VALID) MUST BE GREATER THAN TODAY")
    private LocalDateTime vigent;
}
