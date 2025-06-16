package ec.edu.ucuenca.mspasarelapagos.components.couponValidator.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import ec.edu.ucuenca.mspasarelapagos.components.couponValidator.CouponValidator;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.StudentRegistrationEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.StudentRegistrationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class StudentValidator implements CouponValidator {

    private final StudentRegistrationRepository studentRegistrationRepository;

    @Override
    public Long getTypeId() {
        // ID 2 is for alumni coupons
        return 3L;
    } // each implementation identifies its type

    @Override
    public boolean validate(CouponEntity coupon, PaymentEntity payment) {

        log.info("VALIDATING STUDENT COUPON: " + coupon.getCode() + " " + "PAYMENT ID - " + payment.getIdPayment());

        StudentRegistrationEntity registration = studentRegistrationRepository
                .findByCardnumber(payment.getIdentification()).orElse(null);

        if (registration == null) {
            log.error("ERROR, ENROLLMENT NOT FOUND, NOT A STUDENT");
            throw new PasarelaPagosException("ERROR, ENROLLMENT NOT FOUND, NOT A STUDENT",
                    HttpStatus.FORBIDDEN);
        }
        return true;

    }
}
