package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponCourseMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.AutoDiscountConfigCreateDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseListDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseUpdateDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.AutomaticDiscountConfigService;
import ec.edu.ucuenca.mspasarelapagos.service.CouponCourseService;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sun.enterprise.module.ModuleMetadata.Entry;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Class service implement for coupon course
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@RequiredArgsConstructor
@Service
@Slf4j
@Transactional
public class CouponCourseServiceImpl implements CouponCourseService {

    private final CouponCourseRepository couponCourseRepository;
    private final CouponRepository couponRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentCouponRepository paymentCouponRepository;
    private final CouponCourseMapper couponCourseMapper;
    private final ProductVirtualKeyService productVirtualKeyService;

    /**
     * Method that creates new Coupon Course
     * 
     * @param couponCourse
     * @return coupon course
     */
    @Override
    public CouponCourseDto createCouponCourse(CouponCourseCreateDto couponCourse) {
        try {
            CouponEntity couponEntity = couponRepository
                    .findByIdCouponWithoutVigentandStatus(couponCourse.getCouponId());
            if (couponEntity == null) {
                log.error("ERROR, COUPON NOT FOUND OR NOT VIGENT");
                throw new PasarelaPagosException("ERROR, COUPON NOT FOUND OR NOT VIGENT", HttpStatus.NOT_FOUND);
            }

            Map<String, Object> keyBody = new HashMap<>();
            keyBody.put("configType", PaymentConfigurationEnum.NOVA_COURSE.toString());
            keyBody.put("crn", couponCourse.getProductId());
            keyBody.put("lvlCode", "EC");
            keyBody.put("termCode", "202500");
            keyBody.put("programCode", "ECECPGENE01");

            // For now 1L is continuing education and we only handle coupons for those
            ProductVirtualKeyEntity productVirtualKeyEntity = productVirtualKeyService.getOrCreateVirtualKey(1L,
                    keyBody);

            CouponCourseEntity couponCourseEntity = couponCourseRepository
                    .findByCourseIdAndCouponIdWithoutActive(productVirtualKeyEntity.getIdProductKey(),
                            couponCourse.getCouponId());

            System.out.println("Entity");
            System.out.println(couponCourseEntity);

            if (couponCourseEntity != null) {
                CouponCourseDto dto = updateActiveCouponCourse(couponCourseEntity);
                dto.setProductId(couponCourse.getProductId());
                return dto;
            }

            // CouponCourseDto couponCourseNew = null;

            couponCourseEntity = couponCourseRepository.save(
                    setCouponCourse(couponEntity, productVirtualKeyEntity, couponCourse.getPersonLimit(),
                            couponCourse.getAutoApply()));

            // couponCourseNew = couponCourseMapper.entityTo(couponCourseEntity);
            // couponCourseNew.setAutoApply(couponCourse.getAutoApply());

            // TODO: The coupon course at some point should be tied to virtual key to it can
            // be applied to another other origins. For now its just EC
            //
            // if (couponCourse.getAutoApply()) {
            //
            // Map<String, Object> keyBody = new HashMap<>();
            // keyBody.put("configType", PaymentConfigurationEnum.NOVA_COURSE.toString());
            // keyBody.put("crn", couponCourseEntity.getProductId());
            // keyBody.put("lvlCode", "EC");
            // keyBody.put("termCode", "202500");
            // keyBody.put("programCode", "ECECPGENE01");
            //
            // AutoDiscountConfigCreateDTO autoConfigCreateDto =
            // AutoDiscountConfigCreateDTO.builder()
            // .productBody(keyBody).build();
            //
            // // The originID should come from some kind of DTO but for now 1L (EC origin)
            // is
            // // fine
            // autoConfigService.createConfig(couponCourseEntity.getCoupon().getIdCoupon(),
            // 1L, autoConfigCreateDto);
            //
            // }

            log.info("SUCCESS CREATE COUPON COURSE WITH ID: " + couponCourseEntity.getIdCouponCourse());
            CouponCourseDto dto = couponCourseMapper.entityTo(couponCourseEntity);
            dto.setProductId(couponCourse.getProductId());
            return dto;

        } catch (MapperException exe) {
            log.error("ERROR MAPPING ENTITY FOR COUPON COURSE: " + couponCourse.getCouponId());
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON COURSE: " + couponCourse.getCouponId(), exe);
        } catch (DataIntegrityViolationException de) {
            log.error("ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: " + couponCourse.getCouponId());
            throw new DataIntegrityViolationException(
                    "ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: " + couponCourse.getCouponId());
        }
    }

    /**
     * Method to logically delete a couponCourse
     * 
     * @param idCoupon
     * @param idProduct
     * @return coupon course
     */
    @Override
    public CouponCourseDto deleteCouponCourse(long idCoupon, String idProduct) {
        try {

            Map<String, Object> keyBody = new HashMap<>();
            keyBody.put("configType", PaymentConfigurationEnum.NOVA_COURSE.toString());
            keyBody.put("crn", idProduct);
            keyBody.put("lvlCode", "EC");
            keyBody.put("termCode", "202500");
            keyBody.put("programCode", "ECECPGENE01");

            ProductVirtualKeyEntity productVirtualKeyEntity = productVirtualKeyService.getVirtualKey(1L, keyBody);

            if (productVirtualKeyEntity == null) {
                log.error("ERROR, COUPONCOURSE NOT FOUND");
                throw new PasarelaPagosException("ERROR, COUPONCOURSE", HttpStatus.NOT_FOUND);
            }

            CouponCourseEntity entity = couponCourseRepository
                    .findByCourseIdAndCouponId(productVirtualKeyEntity.getIdProductKey(), idCoupon);
            if (entity == null) {
                log.error("ERROR, COUPONCOURSE NOT FOUND");
                throw new PasarelaPagosException("ERROR, COUPONCOURSE", HttpStatus.NOT_FOUND);
            }

            // Check which course the coupon was used for
            // First we need to know the payments made for the course
            List<PaymentEntity> paymentsList = paymentRepository
                    .ListPaymentsByIdCourse(idProduct);

            // Now we want to know if a relationship exist between the coupon and the
            // payment
            for (PaymentEntity payment : paymentsList) {
                PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                        .findPaymentCouponByIdPaymentandIdCoupon(payment.getIdPayment(), idCoupon);

                // If there is at least one relation, we set the used as true and continue
                if (paymentCouponEntity != null) {
                    log.error("ERROR, COUPON ALREADY USED");
                    throw new PasarelaPagosException("ERROR, COUPON ALREADY USED", HttpStatus.CONFLICT);
                }
            }

            entity.setEstaActivo("N");
            entity.setUsuarioActualizacion("usuarioSinAuditoria");
            entity.setFechaActualizacion(new Date());

            CouponCourseDto dto = couponCourseMapper.entityTo(couponCourseRepository
                    .save(entity));
            log.info("SUCCESS DELETE COUPONCOURSE WITH ID: " + entity.getIdCouponCourse());
            dto.setProductId(idProduct);
            return dto;
        } catch (MapperException exe) {
            log.error("ERROR MAPPING ENTITY FOR COUPON COURSE: " + idCoupon + " - " + idProduct);
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON COURSE: " + idCoupon + " - " + idProduct, exe);
        } catch (DataIntegrityViolationException de) {
            log.error("ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: " + idCoupon + " - " + idProduct);
            throw new DataIntegrityViolationException(
                    "ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: " + +idCoupon + " - " + idProduct);
        }
    }

    /**
     * Method that update Coupon Course
     * 
     * @param couponCourseUpdate
     * @return coupon course
     */
    @Override
    public CouponCourseDto updateCouponCourse(CouponCourseUpdateDto couponCourseUpdate) {

        Map<String, Object> keyBody = new HashMap<>();
        keyBody.put("configType", PaymentConfigurationEnum.NOVA_COURSE.toString());
        keyBody.put("crn", couponCourseUpdate.getProductId());
        keyBody.put("lvlCode", "EC");
        keyBody.put("termCode", "202500");
        keyBody.put("programCode", "ECECPGENE01");

        ProductVirtualKeyEntity productVirtualKeyEntity = productVirtualKeyService.getVirtualKey(1L, keyBody);

        if (productVirtualKeyEntity == null) {
            log.error("ERROR, COUPONCOURSE NOT FOUND");
            throw new PasarelaPagosException("ERROR, COUPONCOURSE", HttpStatus.NOT_FOUND);
        }

        CouponCourseEntity couponCourseEntity = couponCourseRepository
                .findByCourseIdAndCouponId(productVirtualKeyEntity.getIdProductKey(), couponCourseUpdate.getCouponId());

        if (couponCourseEntity == null) {
            log.error("ERROR, COUPON COURSE NOT FOUND");
            throw new PasarelaPagosException("ERROR, COUPON COURSE NOT FOUND", HttpStatus.NOT_FOUND);
        }
        setCouponCourseUpdate(couponCourseEntity, couponCourseUpdate);
        try {
            CouponCourseDto couponCourseNew = couponCourseMapper
                    .entityTo(couponCourseRepository.save(couponCourseEntity));
            couponCourseNew.setProductId(couponCourseUpdate.getProductId());
            log.info("SUCCESS UPDATE COUPON COURSE WITH ID: " + couponCourseNew.getIdCouponCourse());
            return couponCourseNew;
        } catch (MapperException exe) {
            log.error("ERROR MAPPING ENTITY FOR COUPON COURSE: " + couponCourseEntity.getIdCouponCourse());
            throw new MapperException(
                    "ERROR MAPPING ENTITY FOR COUPON COURSE: " + couponCourseEntity.getIdCouponCourse(), exe);
        } catch (DataIntegrityViolationException de) {
            log.error("ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: "
                    + couponCourseUpdate.getCouponId());
            throw new DataIntegrityViolationException("ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: "
                    + couponCourseEntity.getIdCouponCourse());
        }

    }

    /**
     * Method for set new Coupon Course
     * 
     * @param couponEntity
     * @param idCourse
     * @param personLimit
     * @return coupon course
     */
    public CouponCourseEntity setCouponCourse(CouponEntity couponEntity, ProductVirtualKeyEntity productKey,
            int personLimit, Boolean autoApply) {
        CouponCourseEntity couponCourseEntity = new CouponCourseEntity();
        couponCourseEntity.setCoupon(couponEntity);
        couponCourseEntity.setProductId(productKey);
        couponCourseEntity.setPersonLimit(personLimit);
        couponCourseEntity.setAutoApply(autoApply);
        couponCourseEntity.setFechaCreacion(new Date());
        try {
            couponCourseEntity.setUsuarioCreacion(new DatosSession().recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        couponCourseEntity.setEstaActivo("S");
        return couponCourseEntity;
    }

    /**
     * Method that list all Coupon Course by id coupon
     * 
     * @param idCoupon
     * @return list coupon course
     */
    @Override
    public List<CouponCourseListDto> listCouponCourseByCoupon(Long idCoupon) {
        List<CouponCourseEntity> listCouponCourse = couponCourseRepository.listCouponCourseByCouponId(idCoupon);
        if (listCouponCourse == null) {
            log.error("ERROR, COUPON COURSE NOT FOUND WITH ID COPUON: " + idCoupon);
            throw new PasarelaPagosException("ERROR, COUPON COURSE NOT FOUND WITH ID COUPON: " + idCoupon,
                    HttpStatus.NOT_FOUND);
        }
        List<CouponCourseListDto> listCouponCourseListDto = new ArrayList<>();
        for (CouponCourseEntity couponCourseEntity : listCouponCourse) {
            try {
                CouponCourseListDto couponCourse = couponCourseMapper.entityCourseTo(couponCourseEntity);
                couponCourse.setCouponUsed(false);

                // This is a dangerous cast
                couponCourse.setProductId(couponCourseEntity.getProductId().getKeyBody().get("crn").toString());

                // Check which course the coupon was used for
                // First we need to know the payments made for the course
                List<PaymentEntity> paymentsList = paymentRepository
                        .ListPaymentsByIdCourse(couponCourse.getProductId());

                // Now we want to know if a relationship exist between the coupon and the
                // payment
                for (PaymentEntity payment : paymentsList) {
                    PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                            .findPaymentCouponByIdPaymentandIdCoupon(payment.getIdPayment(), idCoupon);

                    // If there is at least one relation, we set the used as true and continue
                    if (paymentCouponEntity != null) {
                        couponCourse.setCouponUsed(true);
                        break;
                    }
                }

                listCouponCourseListDto.add(couponCourse);
            } catch (MapperException exe) {
                log.error("ERROR MAPPING ENTITY FOR COUPON COURSE: " + couponCourseEntity.getIdCouponCourse());
                throw new MapperException(
                        "ERROR MAPPING ENTITY FOR COUPON COURSE: " + couponCourseEntity.getIdCouponCourse(), exe);
            }
        }
        return listCouponCourseListDto;

    }

    /**
     * Method that set Coupon Course update
     * 
     * @param couponCourseEntity
     * @param couponCourse
     * @return coupon course entity
     */
    public CouponCourseEntity setCouponCourseUpdate(CouponCourseEntity couponCourseEntity,
            CouponCourseUpdateDto couponCourse) {
        if (couponCourse.getPersonLimit() != null) {
            couponCourseEntity.setPersonLimit(couponCourse.getPersonLimit());
        }
        if (couponCourse.getAutoApply() != null) {
            couponCourseEntity.setAutoApply(couponCourse.getAutoApply());
        }
        couponCourseEntity.setFechaActualizacion(new Date());
        try {
            couponCourseEntity.setUsuarioActualizacion(new DatosSession().recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        return couponCourseEntity;
    }

    private CouponCourseDto updateActiveCouponCourse(CouponCourseEntity couponCourseEntity) {

        DatosSession datosSession = new DatosSession();
        couponCourseEntity.setEstaActivo("S");
        couponCourseEntity.setFechaActualizacion(new Date());
        try {
            couponCourseEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        couponCourseEntity = couponCourseRepository.save(couponCourseEntity);

        log.info("SUCCESS UPDATE COUPON COURSE WITH ID: " + couponCourseEntity.getIdCouponCourse());
        CouponCourseDto couponCourseNew = couponCourseMapper
                .entityTo(couponCourseEntity);

        return couponCourseNew;
    }

}
