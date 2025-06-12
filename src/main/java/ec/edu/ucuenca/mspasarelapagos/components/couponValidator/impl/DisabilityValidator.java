package ec.edu.ucuenca.mspasarelapagos.components.couponValidator.impl;

import org.springframework.stereotype.Component;

import ec.edu.ucuenca.mspasarelapagos.components.couponValidator.CouponValidator;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DisabilityValidator implements CouponValidator {
    @Override
    public Long getTypeId() {
        // ID 2 is for alumni coupons
        return 1L;
    } // each implementation identifies its type

    @Override
    public boolean validate(CouponEntity coupon, PaymentEntity payment) {
        log.info("VALIDATING DISABILITY COUPON: " + coupon.getCode() + " " + "PAYMENT ID - " + payment.getIdPayment());

        return true;
    }
}
