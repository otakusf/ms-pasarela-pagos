package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentDataInformationDTO {
    private String paymentId;
    private BigDecimal amount;
    private LocalDateTime maxPaymentDate;
    private String reasonPayment;
}
