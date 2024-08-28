package ec.edu.ucuenca.mspasarelapagos.model.domain;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class PaymentCoupon {

    private Long idPaymentCoupon;
    @NotNull(message = "THE PAYMENT IS REQUIRED")
    private Payment payment;
    @NotNull(message = "THE COUPON IS REQUIRED")
    private Coupon coupon;
    @DecimalMax(value = "2",message = "THE DISCOUNT AMOUNT MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal discountAmount;
}
