package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;

/**
 * Class service to payment coupon
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface PaymentTransferService {

    /**
     * Method to create a PaymentCoupon
     * 
     * @param paymentTransferDto cration information
     * @return PaymentCouponDto the created PaymentTransfer
     */
    public PaymentTransferDto createPaymentTransfer(PaymentTransferDto paymentTransferDto);

    PaymentTransferEntity createPaymentTransferEntity(PaymentTransferDto paymentTransferDto);

    /**
     * Method to find a Coupon by payment ID
     * 
     * @param idPayment the ID of the payment
     * @return PaymentTransferDto the found Coupon
     */
    public PaymentTransferDto findPaymentTransferByIdPayment(Long idPayment);

    /**
     * Method to find a Coupon by payment ID
     *
     * @param idPaymentOrder the ID of the payment
     * @return PaymentTransferDto the found Coupon
     */
    public String getImageId(Long idPaymentOrder);

}
