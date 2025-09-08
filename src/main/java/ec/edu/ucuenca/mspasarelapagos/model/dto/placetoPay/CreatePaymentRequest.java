package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaymentRequest {
    private AuthRequest auth;
    private PaymentRequest payment;
    private String returnUrl;
    private String ipAddress;
    private String userAgent;
}
