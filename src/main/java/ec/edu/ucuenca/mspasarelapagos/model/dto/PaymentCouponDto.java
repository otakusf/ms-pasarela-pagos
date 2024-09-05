package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class PaymentCouponDto {

    private Long idPaymentCoupon;
    @NotNull(message = "THE PAYMENT IS REQUIRED")
    private PaymentDto payment;
    @NotNull(message = "THE COUPON IS REQUIRED")
    private CouponDto coupon;
    @NotNull(message = "THE DISCOUNT AMOUNT IS REQUIRED")
    @DecimalMax(value = "2",message = "THE DISCOUNT AMOUNT MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal discountAmount;
}
