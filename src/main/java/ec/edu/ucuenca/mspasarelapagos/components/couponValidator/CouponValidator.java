package ec.edu.ucuenca.mspasarelapagos.components.couponValidator;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;

public interface CouponValidator {
    Long getTypeId(); // each implementation identifies its type

    boolean validate(CouponEntity coupon, PaymentEntity payment);
}
