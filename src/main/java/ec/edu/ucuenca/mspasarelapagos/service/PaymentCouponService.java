package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;

public interface PaymentCouponService {

    public PaymentCouponDto createPaymentCoupon(Long idPayment,Long idCoupon);

    public CouponDto findCoupongByIdPayment(Long idPayment);
}
