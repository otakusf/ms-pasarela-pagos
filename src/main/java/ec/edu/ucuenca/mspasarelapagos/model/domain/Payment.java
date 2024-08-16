package ec.edu.ucuenca.mspasarelapagos.model.domain;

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
public class Payment{
    private Integer idPayment;
    private String idPerson;
    private PaymentStatus paymentStatus;
    private PlataformPay plataformPay;
    private Origin origin;
    private BigDecimal originalAmount;
    private BigDecimal totalDiscountAmount;
    private BigDecimal totalAmount;
    private LocalDateTime vigent;
}
