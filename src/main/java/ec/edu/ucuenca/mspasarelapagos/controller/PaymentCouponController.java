package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class payment coupon controller by different process crud by payment coupon
 * @author mayra.llanos
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/paymentCoupon")
public class PaymentCouponController {

    private final PaymentCouponService paymentCouponService;

    /**
     * Method that creates payment coupon by id payment and id coupon, here validates if the coupon is valid, vigent, even if match the course relation
     * and if the status payment is pending and if don´t exceeds the limit person.
     * @param idPayment, id payment for create relation
     * @param idCoupon, id coupon for create relation
     * @return payment coupon
     */
    @PostMapping("/createPaymentCoupon/{idPayment}/{idCoupon}")
    public ResponseEntity<PaymentCouponDto> createPaymentCoupon(@PathVariable Long idPayment,@PathVariable Long idCoupon) {
        PaymentCouponDto newPaymentCoupon = paymentCouponService.createPaymentCoupon(idPayment,idCoupon);
        return ResponseEntity.ok().body(newPaymentCoupon);
    }

    /**
     * Method that searches coupon by id payment
     * @param idPayment, id payment for find related coupons
     * @return coupon found
     */
    @GetMapping("/findCouponByPayment/{idPayment}")
    public ResponseEntity<CouponDto> findCouponByPayment(@PathVariable Long idPayment) {
        CouponDto newCoupon = paymentCouponService.findCoupongByIdPayment(idPayment);
        return ResponseEntity.ok().body(newCoupon);
    }

    /**
     * Method that delete logic a payment coupon by id payment
     * @param idPayment
     * @return payment coupon
     */
    @DeleteMapping("/deletePaymentCoupon/{idPayment}")
    public ResponseEntity<PaymentCouponDto> deletePaymentCoupon(@PathVariable Long idPayment) {
        PaymentCouponDto newPaymentCoupon=paymentCouponService.deletePaymentCoupon(idPayment);
        return ResponseEntity.ok().body(newPaymentCoupon);
    }
}
