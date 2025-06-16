package ec.edu.ucuenca.mspasarelapagos.components.couponValidator.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import ec.edu.ucuenca.mspasarelapagos.components.couponValidator.CouponValidator;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.ResourceNotFoundException;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.alumni.NewAlumniCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.alumni.model.Alumni;
import feign.FeignException;
import javassist.bytecode.stackmap.BasicBlock.Catch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlumniValidator implements CouponValidator {

    private final NewAlumniCom alumniCom;

    @Override
    public Long getTypeId() {
        // ID 2 is for alumni coupons
        return 2L;
    } // each implementation identifies its type

    @Override
    public boolean validate(CouponEntity coupon, PaymentEntity payment) {
        log.info("VALIDATING ALUMNI COUPON: " + coupon.getCode() + " " + "PAYMENT ID - " + payment.getIdPayment());

        try {
            Alumni alumni = alumniCom.getAlumni(payment.getIdentification());
            if (alumni.getAlumniId() == null)
                return false;
            return true;
        } catch (FeignException e) {
            switch (e.status()) {
                case 404:
                    // throw new PasarelaPagosException("ERROR, ALUMNI NOT FOUND ",
                    // HttpStatus.NOT_FOUND);
                    return false;
                default:
                    // System.out.println("error: " + e.status());
                    log.error("UNEXPECTED ERROR DURING ALUMNI COUPON VALIDATION" + e.getMessage());
                    return false;
            }
        } catch (ResourceNotFoundException e) {
            return false;
        }

    }
}
