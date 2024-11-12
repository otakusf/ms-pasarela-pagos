package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;
/**
 * Class service to payment coupon
 * @author mayra.llanos
 * @version 1.0
 */
public interface PaymentCouponService {

    /**
     * Method to create a PaymentCoupon
     * @param idPayment the ID of the payment
     * @param idCoupon the ID of the Coupon
     * @return PaymentCouponDto the created PaymentCoupon
     */
    public PaymentCouponDto createPaymentCoupon(Long idPayment, Long idCoupon);

    /**
     * Method to find a Coupon by payment ID
     * @param idPayment the ID of the payment
     * @return CouponDto the found Coupon
     */
    public CouponDto findCoupongByIdPayment(Long idPayment);

    /**
     * Method to delete logic a PaymentCoupon
     * @param idPayment
     * @return
     */
    public PaymentCouponDto deletePaymentCoupon(Long idPayment);
}
