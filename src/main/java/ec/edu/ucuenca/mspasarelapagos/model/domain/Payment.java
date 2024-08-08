package ec.edu.ucuenca.mspasarelapagos.model.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
public class Payment{
    private Integer idPayment;
    private String personId;
    private PaymentStatus status;
    private PlataformPay platform;
    private Origin origin;
    private BigDecimal amount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private LocalDateTime vigent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
