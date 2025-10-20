package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentCouponMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentCouponService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Class service implement for payment coupon
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class PaymentCouponServiceImpl implements PaymentCouponService {

    private final PaymentCouponRepository paymentCouponRepository;
    private final PaymentRepository paymentRepository;
    private final CouponRepository couponRepository;
    private final CouponCourseRepository couponCourseRepository;
    private final PaymentCouponMapper paymentCouponMapper;
    private final CouponMapper couponMapper;
    private final PaymentOrderRepository paymentOrderRepository;
    private final ProductVirtualKeyService productVirtualKeyService;

    /**
     * Method that create payment coupon
     * 
     * @param idPayment
     * @param idCoupon
     * @return payment coupon
     */
    @Override
    public PaymentCouponDto createPaymentCoupon(Long idPayment, Long idCoupon) {
        PaymentStatus paymentStatus = PaymentStatus.PENDING;
        PaymentEntity paymentEntity = getPaymentEntity(idPayment);
        PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                .findPaymentCouponByIdPaymentandIdCoupon(idPayment, idCoupon);
        if (paymentCouponEntity != null && paymentCouponEntity.getCoupon().getIdCoupon() == idCoupon) {
            return updateActiveCoupon(paymentCouponEntity);
        } else {
            if (paymentStatus.equals(paymentEntity.getPaymentStatus())) {
                return createPaymentWithValidation(idPayment, idCoupon, paymentEntity);
            } else {
                log.error("THIS PAYMENT IS PAID OR CANCELED");
                throw new PasarelaPagosException("THIS PAYMENT IS PAID OR CANCELED", HttpStatus.NOT_FOUND);
            }
        }
    }

    /**
     * Method that find coupon by id payment
     * 
     * @param idPayment
     * @return Coupon dto
     */
    @Override
    public CouponDto findCoupongByIdPayment(Long idPayment) {
        PaymentCouponEntity paymentCouponEntity = paymentCouponRepository.findPaymentCouponByIdPayment(idPayment);
        if (paymentCouponEntity != null) {
            return couponMapper.entityTo(paymentCouponEntity.getCoupon());
        } else {
            log.error("COUPON NOT FOUND");
            throw new PasarelaPagosException("COUPON NOT FOUND", HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Method that delete logic payment coupon
     * 
     * @param idPayment
     * @return payment coupon
     */
    @Override
    public PaymentCouponDto deletePaymentCoupon(Long idPayment) {
        DatosSession datosSession = new DatosSession();
        PaymentCouponEntity paymentCouponEntity = paymentCouponRepository.findPaymentCouponByIdPayment(idPayment);
        if (paymentCouponEntity != null) {
            paymentCouponEntity.setEstaActivo("N");
            paymentCouponEntity.setFechaActualizacion(new Date());
            try {
                paymentCouponEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
            } catch (UCuencaException e) {
                throw new RuntimeException(e);
            }
            PaymentCouponDto paymentCouponNew = paymentCouponMapper
                    .entityTo(paymentCouponRepository.save(paymentCouponEntity));
            log.info("SUCCESS DELETE PAYMENT COUPON WITH ID: " + paymentCouponEntity.getIdPaymentCoupon());
            return paymentCouponNew;
        } else {
            log.error("PAYMENT COUPON NOT FOUND");
            throw new PasarelaPagosException("PAYMENT COUPON NOT FOUND", HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Method that calculate tha value discount
     * 
     * @param percentageDiscountValue
     * @param totalAmount
     * @return value discount
     */
    public BigDecimal discountCalculation(BigDecimal percentageDiscountValue, BigDecimal totalAmount) {
        BigDecimal percentageHundred = new BigDecimal("100");
        BigDecimal percentageDiscount = percentageDiscountValue.divide(percentageHundred);
        return totalAmount.multiply(percentageDiscount).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Method that set new payment coupon
     * 
     * @param couponEntity
     * @param paymentEntity
     * @param couponCourseEntity
     * @return PaymentCouponDto
     */
    public PaymentCouponDto setPaymentCoupon(CouponEntity couponEntity, PaymentEntity paymentEntity,
            CouponCourseEntity couponCourseEntity) {
        DatosSession datosSession = new DatosSession();
        PaymentCouponEntity paymentCouponEntityNew = new PaymentCouponEntity();
        paymentCouponEntityNew.setCoupon(couponEntity);
        BigDecimal discountValue = discountCalculation(couponEntity.getDiscountPercentage(),
                paymentEntity.getOriginalAmount());
        paymentCouponEntityNew.setDiscountAmount(discountValue);
        paymentCouponEntityNew.setPayment(paymentEntity);

        PaymentOrderEntity order = paymentEntity.getPaymentOrder();
        order.setTotalAmount(order.getTotalAmount().subtract(discountValue));

        try {
            Date currentDate = new Date();
            String user = datosSession.recuperaUsuario();
            paymentCouponEntityNew.setUsuarioCreacion(user);
            paymentCouponEntityNew.setFechaCreacion(currentDate);
            order.setFechaActualizacion(currentDate);
            order.setUsuarioActualizacion(user);

        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
        paymentOrderRepository.save(order);
        PaymentCouponDto paymentCouponNew = paymentCouponMapper
                .entityTo(paymentCouponRepository.save(paymentCouponEntityNew));
        couponCourseEntity.setPersonLimit(couponCourseEntity.getPersonLimit() - 1);
        couponCourseRepository.save(couponCourseEntity);
        couponRepository.save(couponEntity);
        log.info("SUCCESS CREATE PAYMENT COUPON WITH ID: " + paymentCouponNew.getIdPaymentCoupon());
        return paymentCouponNew;
    }

    /**
     * Method that return payment entity if exist
     * 
     * @param idPayment
     * @return payment entity
     */
    private PaymentEntity getPaymentEntity(Long idPayment) {
        PaymentEntity paymentEntity = paymentRepository.findByIdPayment(idPayment);
        if (paymentEntity == null) {
            log.error("THE PAYMENT HAS NOT YET BEEN GENERATED");
            throw new PasarelaPagosException("THE PAYMENT HAS NOT YET BEEN GENERATED", HttpStatus.NOT_FOUND);
        }
        return paymentEntity;
    }

    /**
     * Method that return coupon entity if exist
     * 
     * @param idCoupon
     * @return coupon entity
     */
    private CouponEntity getCouponEntity(Long idCoupon) {
        CouponEntity couponEntity = couponRepository.findByIdCoupon(idCoupon);
        if (couponEntity == null) {
            log.error("COUPON NOT FOUND OR NOT VIGENT");
            throw new PasarelaPagosException("COUPON NOT FOUND OR NOT VIGENT", HttpStatus.NOT_FOUND);
        }
        return couponEntity;
    }

    /**
     * Method that return coupon course entity if exist
     * 
     * @param couponEntity
     * @param paymentEntity
     * @return coupon course entity
     */
    private CouponCourseEntity getCouponCourseEntity(CouponEntity couponEntity, PaymentEntity paymentEntity) {

        // NovaCourseConfiguration config = (NovaCourseConfiguration)
        // paymentEntity.getConfigs().get(0).getConfig();

        NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().iterator().next()
                .getConfig();

        Map<String, Object> keyBody = new HashMap<>();
        keyBody.put("configType", PaymentConfigurationEnum.NOVA_COURSE.toString());
        keyBody.put("crn", paymentEntity.getProductId());
        keyBody.put("lvlCode", "EC");
        keyBody.put("termCode", "202500");
        keyBody.put("programCode", config.getProgramCode());

        ProductVirtualKeyEntity virtualKeyEntity = productVirtualKeyService
                .getVirtualKey(paymentEntity.getOrigin().getIdOrigin(), keyBody);

        if (virtualKeyEntity == null)
            return null;

        CouponCourseEntity couponCourseEntity = couponCourseRepository
                .findByCourseIdAndCoupon(virtualKeyEntity, couponEntity);
        if (couponCourseEntity != null && couponCourseEntity.getPersonLimit() > 0) {
            return couponCourseEntity;
        }
        return null;
    }

    /**
     * Method that create payment coupon with validation
     * 
     * @param idPayment
     * @param idCoupon
     * @param paymentEntity
     * @return
     */
    private PaymentCouponDto createPaymentWithValidation(Long idPayment, Long idCoupon, PaymentEntity paymentEntity) {
        if (paymentCouponRepository.findPaymentCouponByIdPayment(idPayment) == null) {
            CouponEntity couponEntity = getCouponEntity(idCoupon);
            // CouponCourseEntity couponCourseEntity = getCouponCourseEntity(couponEntity,
            // paymentEntity);
            //
            // NovaCourseConfiguration config = (NovaCourseConfiguration)
            // paymentEntity.getConfigs().get(0).getConfig();
            NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().iterator().next()
                    .getConfig();

            Map<String, Object> keyBody = new HashMap<>();
            keyBody.put("configType", PaymentConfigurationEnum.NOVA_COURSE.toString());
            keyBody.put("crn", paymentEntity.getProductId());
            keyBody.put("lvlCode", config.getLvlCode());
            keyBody.put("termCode", config.getTermCode());
            keyBody.put("programCode", config.getProgramCode());

            ProductVirtualKeyEntity virtualKeyEntity = productVirtualKeyService
                    .getVirtualKey(paymentEntity.getOrigin().getIdOrigin(), keyBody);

            if (virtualKeyEntity == null) {
                log.error("COUPON-COURSE NOT FOUND");
                throw new PasarelaPagosException("COUPON-COURSE NOT FOUND", HttpStatus.NOT_FOUND);
            }

            CouponCourseEntity couponCourseEntity = couponCourseRepository
                    .findByCourseIdAndCoupon(virtualKeyEntity, couponEntity);

            if (couponCourseEntity == null) {
                log.error("COUPON-COURSE NOT FOUND");
                throw new PasarelaPagosException("COUPON-COURSE NOT FOUND", HttpStatus.NOT_FOUND);
            }

            if (couponCourseEntity.getPersonLimit() == 0) {
                log.error("COUPON LIMIT SURPASSED");
                throw new PasarelaPagosException("COUPON LIMIT SURPASSED", HttpStatus.CONFLICT);
            }

            // if (couponCourseEntity != null) {
            return setPaymentCoupon(couponEntity, paymentEntity, couponCourseEntity);
            // } else {
            // log.error("COUPON COURSE NOT FOUND OR NOT LIMIT PERSON");
            // throw new PasarelaPagosException("COUPON COURSE NOT FOUND OR NOT LIMIT
            // PERSON", HttpStatus.NOT_FOUND);
            // }
        } else {
            log.error("ONLY ONE COUPON PER PAYMENT IS ALLOWED");
            throw new PasarelaPagosException("ONLY ONE COUPON PER PAYMENT IS ALLOWED", HttpStatus.FORBIDDEN);
        }
    }

    /**
     * Method that update active coupon in create method
     * 
     * @param paymentCouponEntity
     * @return
     */
    private PaymentCouponDto updateActiveCoupon(PaymentCouponEntity paymentCouponEntity) {
        DatosSession datosSession = new DatosSession();
        paymentCouponEntity.setEstaActivo("S");
        paymentCouponEntity.setFechaActualizacion(new Date());
        try {
            paymentCouponEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        PaymentCouponDto paymentCouponNew = paymentCouponMapper
                .entityTo(paymentCouponRepository.save(paymentCouponEntity));
        log.info("SUCCESS DELETE PAYMENT COUPON WITH ID: " + paymentCouponEntity.getIdPaymentCoupon());
        return paymentCouponNew;
    }
}
