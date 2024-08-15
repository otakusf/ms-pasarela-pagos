package ec.edu.ucuenca.mspasarelapagos.model.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class PaymentCoupon {

    private Integer idPaymentCoupons;
    private Payment payment;
    private Coupon coupon;
    private BigDecimal discountAmount;
}
