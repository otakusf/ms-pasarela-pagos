package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentCouponMapper;
import ec.edu.ucuenca.mspasarelapagos.comunication.AlumniCom;
import ec.edu.ucuenca.mspasarelapagos.comunication.EnrollmentCom;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentStatusRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentCouponService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.Map;

@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class PaymentCouponServiceImpl implements PaymentCouponService {

    private final PaymentCouponRepository paymentCouponRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final CouponRepository couponRepository;
    private final CouponCourseRepository couponCourseRepository;
    private final PaymentCouponMapper paymentCouponMapper;
    private final AlumniCom alumniCom;
    private final EnrollmentCom enrollmentCom;

    @Override
    public PaymentCouponDto createPaymentCoupon(Long idPayment, Long idCoupon) {
        PaymentStatusEntity paymentStatusEntity = getPaymentStatusEntity();
        PaymentEntity paymentEntity = getPaymentEntity(idPayment);
        if (validateStatusPayment(paymentStatusEntity, paymentEntity)){
            if (paymentCouponRepository.listAllPaymentsCouponsByPaymentId(idPayment).size()==0){
                CouponEntity couponEntity = getCouponEntity(idCoupon);
                CouponCourseEntity couponCourseEntity = getCouponCourseEntity(couponEntity, paymentEntity);
                if (couponCourseEntity!=null) {
                    return setPaymentCoupon(couponEntity, paymentEntity, couponCourseEntity);
                }else{
                    log.error("COUPON COURSE NOT FOUND OR NOT LIMIT PERSON");
                    throw new PasarelaPagosException("COUPON COURSE NOT FOUND OR NOT LIMIT PERSON", HttpStatus.NOT_FOUND);
                }
            }else{
                log.error("ONLY ONE COUPON PER PAYMENT IS ALLOWED");
                throw new PasarelaPagosException("ONLY ONE COUPON PER PAYMENT IS ALLOWED", HttpStatus.NOT_FOUND);
            }
        }else {
            log.error("THIS PAYMENT IS PAID OR CANCELED");
            throw new PasarelaPagosException("THIS PAYMENT IS PAID OR CANCELED", HttpStatus.NOT_FOUND);
        }
    }

    @Override
    public boolean validCoupon(Long idPayment, String codeCoupon) {
        PaymentEntity paymentEntity=paymentRepository.findByIdPayment(idPayment);
        CouponEntity coupon=couponRepository.findByCodeAndCouponValid(codeCoupon);
        CouponCourseEntity couponCourseEntity=couponCourseRepository.findByCoupon(coupon);
        if(coupon==null){
            log.error("ERROR, COUPON NOT FOUND ");
            throw new PasarelaPagosException("ERROR, COUPON NOT FOUND ", HttpStatus.NOT_FOUND);
        } else {
            if (paymentEntity.getCourseId().equals(couponCourseEntity.getCourseId())) {
                boolean validate=validateFirstType(coupon, paymentEntity);
                boolean validateSecond=validateSecondType(coupon, paymentEntity);
                if (validate || validateSecond) {
                    return true;
                }
            }
            log.error("ERROR, COUPON NOT MATCH WITH COURSE ");
            throw new PasarelaPagosException("ERROR, COUPON NOT MATCH WITH COURSE ", HttpStatus.NOT_FOUND);
        }
    }

    public BigDecimal discountCalculation(BigDecimal percentageDiscountValue, BigDecimal totalAmount) {
        BigDecimal percentageHundred = new BigDecimal("100");
        BigDecimal percentageDiscount = percentageDiscountValue.divide(percentageHundred);
        return totalAmount.multiply(percentageDiscount).setScale(2, RoundingMode.HALF_UP);
    }

    public PaymentCouponDto setPaymentCoupon(CouponEntity couponEntity, PaymentEntity paymentEntity, CouponCourseEntity couponCourseEntity) {
        DatosSession datosSession=new DatosSession();
        PaymentCouponEntity paymentCouponEntityNew = new PaymentCouponEntity();
        paymentCouponEntityNew.setCoupon(couponEntity);
        BigDecimal discountValue=discountCalculation(couponEntity.getDiscountPercentage(),paymentEntity.getOriginalAmount());
        paymentCouponEntityNew.setDiscountAmount(discountValue);
        paymentCouponEntityNew.setPayment(paymentEntity);
        paymentCouponEntityNew.setFechaCreacion(new Date());
        try {
            paymentCouponEntityNew.setUsuarioCreacion(datosSession.recuperaUsuario());
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
        PaymentCouponDto paymentCouponNew=paymentCouponMapper.entityTo(paymentCouponRepository.save(paymentCouponEntityNew));
        couponCourseEntity.setPersonLimit(couponCourseEntity.getPersonLimit()-1);
        couponCourseRepository.save(couponCourseEntity);
        couponRepository.save(couponEntity);
        log.info("SUCCESS CREATE PAYMENT COUPON WITH ID: "+paymentCouponNew.getIdPaymentCoupon());
        return paymentCouponNew;
    }

    private PaymentStatusEntity getPaymentStatusEntity() {
        return paymentStatusRepository.findByStatusName("PENDIENTE");
    }

    private PaymentEntity getPaymentEntity(Long idPayment) {
        PaymentEntity paymentEntity = paymentRepository.findByIdPayment(idPayment);
        if (paymentEntity == null) {
            log.error("THE PAYMENT HAS NOT YET BEEN GENERATED");
            throw new PasarelaPagosException("THE PAYMENT HAS NOT YET BEEN GENERATED", HttpStatus.NOT_FOUND);
        }
        return paymentEntity;
    }

    private boolean validateStatusPayment(PaymentStatusEntity paymentStatusEntity, PaymentEntity paymentEntity) {
        if (paymentStatusEntity.getIdPaymentStatus().equals(paymentEntity.getPaymentStatus().getIdPaymentStatus())) {
            return true;
        }
        return false;
    }

    private CouponEntity getCouponEntity(Long idCoupon) {
        CouponEntity couponEntity = couponRepository.findByIdCoupon(idCoupon);
        if (couponEntity == null ) {
            log.error("COUPON NOT FOUND OR NOT VIGENT");
            throw new PasarelaPagosException("COUPON NOT FOUND OR NOT VIGENT", HttpStatus.NOT_FOUND);
        }
        return couponEntity;
    }

    private CouponCourseEntity getCouponCourseEntity(CouponEntity couponEntity, PaymentEntity paymentEntity) {
        CouponCourseEntity couponCourseEntity=couponCourseRepository.findByCourseIdAndCouponId(paymentEntity.getCourseId(),couponEntity.getIdCoupon());
        if (couponCourseEntity != null && couponCourseEntity.getPersonLimit() > 0) {
            return couponCourseEntity;
        }
        return null;
    }

    private boolean validateFirstType(CouponEntity coupon, PaymentEntity paymentEntity){
        if (coupon.getTypeCoupon().getIdTypeCoupon() == 1) {
            return true;
        }
        if (coupon.getTypeCoupon().getIdTypeCoupon() == 2) {
            //validar Alumni
            Map<String, Object> alumniMap = (Map<String, Object>) alumniCom.getDataAlumni(paymentEntity.getIdentification(), "noToken");
            if (alumniMap == null) {
                log.error("ERROR, ALUMNI NOT FOUND ");
                throw new PasarelaPagosException("ERROR, ALUMNI NOT FOUND ", HttpStatus.NOT_FOUND);
            } else {
                return true;
            }
        }
        return false;
    }

    private boolean validateSecondType(CouponEntity coupon, PaymentEntity paymentEntity){
        Map<String, Object> enrollmentMap= (Map<String, Object>) enrollmentCom.getDataStudent(paymentEntity.getIdPerson(), "noToken");
        if (coupon.getTypeCoupon().getIdTypeCoupon() == 3) {
            //validar Estudiante por facultad
            if (enrollmentMap == null && enrollmentMap.get("idFacultad").equals(coupon.getIdFaculty())) {
                log.error("ERROR, ENROLLMENT NOT FOUND OR NOT MATCH FACULTY");
                throw new PasarelaPagosException("ERROR, ENROLLMENT NOT FOUND OR NOT MATCH FACULTY", HttpStatus.NOT_FOUND);
            } else {
                return true;
            }
        }
        if (coupon.getTypeCoupon().getIdTypeCoupon() == 4) {
            //validar Estudiante general
            if (enrollmentMap == null) {
                log.error("ERROR, ENROLLMENT NOT FOUND ");
                throw new PasarelaPagosException("ERROR, ENROLLMENT NOT FOUND ", HttpStatus.NOT_FOUND);
            } else {
                return true;
            }
        }
        return false;
    }
}
