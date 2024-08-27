package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentCouponMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.domain.PaymentCoupon;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jvnet.hk2.annotations.Service;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.Date;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentCouponServiceImpl implements PaymentCouponService {

    private final PaymentCouponRepository paymentCouponRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final CouponRepository couponRepository;
    private final CouponCourseRepository couponCourseRepository;
    private final PaymentCouponMapper paymentCouponMapper;

    @Override
    public PaymentCoupon createPaymentCoupon(Long idPayment,String codeCoupon) {
        try {
            DatosSession datosSession=new DatosSession();
            PaymentStatusEntity paymentStatusEntity = paymentStatusRepository.findByStatusName("PENDIENTE");
            //PaymentEntity paymentEntity = paymentRepository.findPaymentByIdPersonAndVigent(idPerson, Long.valueOf(paymentStatusEntity.getIdPaymentStatus()));
            PaymentEntity paymentEntity=paymentRepository.findByIdPayment(idPayment);
            if (paymentEntity != null){
                if (paymentStatusEntity.getIdPaymentStatus().equals(paymentEntity.getPaymentStatus().getIdPaymentStatus())){
                    CouponEntity couponEntity= couponRepository.findByCodeAndCouponValid(codeCoupon);
                    if (couponEntity != null && couponEntity.getPersonLimit()>0){
                        CouponCourseEntity couponCourseEntity = couponCourseRepository.findByCoupon(couponEntity);
                        if (couponCourseEntity!=null){
                            PaymentCouponEntity paymentCouponEntity = new PaymentCouponEntity();
                            paymentCouponEntity.setCoupon(couponEntity);
                            BigDecimal discountValue=discountCalculation(couponEntity.getDiscountPercentage(),paymentEntity.getOriginalAmount());
                            paymentCouponEntity.setDiscountAmount(discountValue);
                            paymentCouponEntity.setPayment(paymentEntity);
                            paymentCouponEntity.setFechaCreacion(new Date());
                            try {
                                paymentCouponEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
                            } catch (Exception e) {
                                log.error(e.getMessage());
                                throw new RuntimeException(e);
                            }
                            PaymentCoupon paymentCouponNew=paymentCouponMapper.entityTo(paymentCouponRepository.save(paymentCouponEntity));
                            couponEntity.setPersonLimit(couponEntity.getPersonLimit()-1);
                            couponRepository.save(couponEntity);
                            log.info("SUCCESS CREATE PAYMENT COUPON WITH ID: "+paymentCouponNew.getIdPaymentCoupon());
                            return paymentCouponNew;
                        }else {
                            log.error("COUPON COURSE NOT FOUND");
                            throw new PasarelaPagosException("COUPON COURSE NOT FOUND", HttpStatus.NOT_FOUND);
                        }
                    } else {
                        log.error("COUPON NOT FOUND OR NOT VIGENT");
                        throw new PasarelaPagosException("COUPON NOT FOUND OR NOT VIGENT", HttpStatus.NOT_FOUND);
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
            log.error("ERROR MAPPING ENTITY FOR PAYMENT COUPON: "+codeCoupon);
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT COUPON: " + codeCoupon);
        }
    }

    public BigDecimal discountCalculation(BigDecimal percentageDiscountValue, BigDecimal totalAmount) {
        BigDecimal percentageHundred = new BigDecimal("100");
        BigDecimal percentageDiscount = percentageDiscountValue.divide(percentageHundred);
        return totalAmount.multiply(percentageDiscount);
    }

}
