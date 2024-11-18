package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Class dto object payment coupon
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class PaymentCouponDto {

    /**
     * id payment coupon
     */
    private Long idPaymentCoupon;
    /**
     * payment object for relation with coupon
     */
    @NotNull(message = "THE PAYMENT IS REQUIRED")
    private PaymentDto payment;
    /**
     * coupon object for relation with payment
     */
    @NotNull(message = "THE COUPON IS REQUIRED")
    @Min(value = 0, message = "THE COUPON MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE COUPON MUST BE INTEGER")
    private CouponDto coupon;
    /**
     * discount amount for payment coupon
     */
    @NotNull(message = "THE DISCOUNT AMOUNT IS REQUIRED")
    @DecimalMin(value = "0.00",message = "THE DISCOUNT AMOUNT LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2,message = "THE DISCOUNT AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal discountAmount;
}
