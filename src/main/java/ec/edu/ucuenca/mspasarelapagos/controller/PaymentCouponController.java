package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/paymentCoupon")
public class PaymentCouponController {

    private final PaymentCouponService paymentCouponService;

    @PostMapping("/createPaymentCoupon/{idPayment}/{idCoupon}")
    public ResponseEntity<PaymentCouponDto> createPaymentCoupon(@PathVariable Long idPayment,@PathVariable Long idCoupon) {
        PaymentCouponDto newPaymentCoupon = paymentCouponService.createPaymentCoupon(idPayment,idCoupon);
        return ResponseEntity.ok().body(newPaymentCoupon);
    }

    @PostMapping("/validCoupon/{idPayment}/{codeCoupon}")
    public boolean validCoupon(Long idPayment, String codeCoupon){
        return paymentCouponService.validCoupon(idPayment, codeCoupon);
    }
}
