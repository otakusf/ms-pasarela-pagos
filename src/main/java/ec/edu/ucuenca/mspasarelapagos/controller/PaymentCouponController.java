package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.domain.PaymentCoupon;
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

    @PostMapping("/createPaymentCoupon/{idPerson}/{codeCoupon}")
    public ResponseEntity<PaymentCoupon> createPaymentCoupon(@PathVariable String idPerson, @PathVariable String codeCoupon) {
        PaymentCoupon newPaymentCoupon = paymentCouponService.createPaymentCoupon(idPerson, codeCoupon);
        return ResponseEntity.ok().body(newPaymentCoupon);
    }
}
