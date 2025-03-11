package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentOrderDto {
    private Long idPaymentOrder;
    private String publicCode;
    private String identification;
    private BigDecimal totalAmount;
    private PaymentOrderStatus paymentOrderStatus;
    private LocalDateTime validUntil;
    private List<PaymentDto> payments;
    private String observation;
    private LocalDateTime FechaCreacion;
    private LocalDateTime dateCompleted;
    private BillDataDto billData;
    private String notificationEmail;
    private PlataformPayDto plataformPay;
}
