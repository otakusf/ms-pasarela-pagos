package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.domain.PaymentCoupon;

public interface PaymentCouponService {

    public PaymentCoupon createPaymentCoupon(Long idPayment, String codeCoupon);
}
