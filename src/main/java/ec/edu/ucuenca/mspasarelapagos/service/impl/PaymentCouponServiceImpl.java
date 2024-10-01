package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentCouponMapper;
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

    @Override
    public PaymentCouponDto createPaymentCoupon(Long idPayment, Long idCoupon) {
        PaymentStatusEntity paymentStatusEntity = getPaymentStatusEntity();
        PaymentEntity paymentEntity = getPaymentEntity(idPayment);
        if (validateStatusPayment(paymentStatusEntity, paymentEntity)){
            if (paymentCouponRepository.listAllPaymentsCouponsByPaymentId(idPayment).size()==0){
                CouponEntity couponEntity = getCouponEntity(idCoupon);
                if (getCouponCourseEntity(couponEntity)){
                    return setPaymentCoupon(couponEntity, paymentEntity);
                }
                else {
                    log.error("COUPON COURSE NOT FOUND");
                    throw new PasarelaPagosException("COUPON COURSE NOT FOUND", HttpStatus.NOT_FOUND);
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
/*
    @Override
    public PaymentCouponDto createPaymentCoupon(Long idPayment,Long idCoupon) {
        try {
            PaymentStatusEntity paymentStatusEntity = paymentStatusRepository.findByStatusName("PENDIENTE");
            PaymentEntity paymentEntity=paymentRepository.findByIdPayment(idPayment);
            if (paymentEntity != null){
                if (paymentStatusEntity.getIdPaymentStatus().equals(paymentEntity.getPaymentStatus().getIdPaymentStatus())){
                    CouponEntity couponEntity= couponRepository.findByIdCoupon(idCoupon);
                    if (couponEntity != null && couponEntity.getPersonLimit()>0){
                        CouponCourseEntity couponCourseEntity = couponCourseRepository.findByCoupon(couponEntity);
                        if (couponCourseEntity!=null){
                            return setPaymentCoupon(couponEntity,paymentEntity);
                        }else {
                            log.error("COUPON COURSE NOT FOUND");
                            throw new PasarelaPagosException("COUPON COURSE NOT FOUND", HttpStatus.NOT_FOUND);
                        }
                    } else {
                        log.error("COUPON NOT FOUND, NOT VIGENT OR NOT LIMIT PERSON");
                        throw new PasarelaPagosException("COUPON NOT FOUND, NOT VIGENT OR NOT LIMIT PERSON", HttpStatus.NOT_FOUND);
                    }
                }
                else {
                    log.error("THIS PAYMENT IS PAID OR CANCELED ");
                    throw new PasarelaPagosException("THIS PAYMENT IS PAID OR CANCELED ",HttpStatus.NOT_FOUND);
                }
            }else{
                log.error("THE PAYMENT HAS NOT YET BEEN GENERATED");
                throw new PasarelaPagosException("THE PAYMENT HAS NOT YET BEEN GENERATED",HttpStatus.NOT_FOUND);
            }
        }catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT COUPON: "+e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT COUPON: " + e.getMessage());
        }
    }*/

    public BigDecimal discountCalculation(BigDecimal percentageDiscountValue, BigDecimal totalAmount) {
        BigDecimal percentageHundred = new BigDecimal("100");
        BigDecimal percentageDiscount = percentageDiscountValue.divide(percentageHundred);
        return totalAmount.multiply(percentageDiscount).setScale(2, RoundingMode.HALF_UP);
    }

    public PaymentCouponDto setPaymentCoupon(CouponEntity couponEntity, PaymentEntity paymentEntity) {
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
        couponEntity.setPersonLimit(couponEntity.getPersonLimit()-1);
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
        if (couponEntity == null || couponEntity.getPersonLimit() <= 0) {
            log.error("COUPON NOT FOUND, NOT VIGENT OR NOT LIMIT PERSON");
            throw new PasarelaPagosException("COUPON NOT FOUND, NOT VIGENT OR NOT LIMIT PERSON", HttpStatus.NOT_FOUND);
        }
        return couponEntity;
    }

    private Boolean getCouponCourseEntity(CouponEntity couponEntity) {
        CouponCourseEntity couponCourseEntity = couponCourseRepository.findByCoupon(couponEntity);
        if (couponCourseEntity != null) {
            return true;
        }
        return false;
    }
}
