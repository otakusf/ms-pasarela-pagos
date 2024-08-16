package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentCouponMapper;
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
import ec.edu.ucuenca.util.exception.UCuencaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jvnet.hk2.annotations.Service;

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
    public PaymentCoupon createPaymentCoupon(String idPerson, String codeCoupon) {
        try {
            DatosSession datosSession=new DatosSession();
            PaymentStatusEntity paymentStatusEntity = paymentStatusRepository.findByStatusName("PENDIENTE");
            PaymentEntity paymentEntity = paymentRepository.findPaymentByIdPersonAndVigent(idPerson, Long.valueOf(paymentStatusEntity.getIdPaymentStatus()));
            if (paymentEntity != null){
                if (paymentStatusEntity.getIdPaymentStatus().equals(paymentEntity.getPaymentStatus().getIdPaymentStatus())){
                    CouponEntity couponEntity= couponRepository.findByCodeAndCouponValid(codeCoupon);
                    if (couponEntity != null) {
                        CouponCourseEntity couponCourseEntity = couponCourseRepository.findByCoupon(couponEntity);
                        if (couponCourseEntity!=null){
                            PaymentCouponEntity paymentCouponEntity = new PaymentCouponEntity();
                            paymentCouponEntity.setCoupon(couponEntity);
                            BigDecimal discountValue=discountCalculation(couponEntity.getDiscountPercentage(),paymentEntity.getOriginalAmount());
                            paymentCouponEntity.setDiscountAmount(discountValue);
                            paymentCouponEntity.setPayment(paymentEntity);
                            paymentCouponEntity.setFechaCreacion(new Date());
                            paymentCouponEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
                            PaymentCoupon paymentCouponNew=paymentCouponMapper.entityTo(paymentCouponRepository.save(paymentCouponEntity));
                            log.info("SUCCESS CREATE PAYMENT COUPON WITH ID: "+paymentCouponNew.getIdPaymentCoupon());
                            return paymentCouponNew;
                        }else {
                            throw new UCuencaException("Coupon Course not found ");
                        }
                    } else {
                        throw new UCuencaException("Coupon not found or not vigent ");
                    }
                }
                else {
                    throw new UCuencaException("This payment is PAID or CANCELED ");
                }
            }else{
                throw new UCuencaException("The payment has not yet been generated ");
            }

        }catch (UCuencaException e) {
            log.error("Error creating payment coupon: ", e);
            throw new RuntimeException(e);
        }
    }

    public BigDecimal discountCalculation(BigDecimal percentageDiscountValue, BigDecimal totalAmount) {
        BigDecimal percentageHundred = new BigDecimal("100");
        BigDecimal percentageDiscount = percentageDiscountValue.divide(percentageHundred);
        return totalAmount.multiply(percentageDiscount);
    }

}
