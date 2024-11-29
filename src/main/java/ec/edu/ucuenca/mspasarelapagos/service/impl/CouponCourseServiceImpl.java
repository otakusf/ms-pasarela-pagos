package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponCourseMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseListDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseUpdateDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.service.CouponCourseService;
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
import java.util.List;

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
    private final CouponCourseMapper couponCourseMapper;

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

            CouponCourseEntity couponCourseEntity = couponCourseRepository
                    .findByCourseIdAndCouponIdWithoutActive(couponCourse.getCourseId(), couponCourse.getCouponId());

            System.out.println("Entity");
            System.out.println(couponCourseEntity);

            if (couponCourseEntity != null) {
                return updateActiveCouponCourse(couponCourseEntity);
            } else {
                CouponCourseDto couponCourseNew = null;

                couponCourseNew = couponCourseMapper.entityTo(couponCourseRepository
                        .save(setCouponCourse(couponEntity, couponCourse.getCourseId(),
                                couponCourse.getPersonLimit())));
                log.info("SUCCESS CREATE COUPON COURSE WITH ID: " + couponCourseNew.getIdCouponCourse());
                return couponCourseNew;
            }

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
     * @param couponCourse
     * @return coupon course
     */
    @Override
    public CouponCourseDto deleteCouponCourse(long idCoupon, String idCourse) {
        try {
            CouponCourseEntity entity = couponCourseRepository.findByCourseIdAndCouponId(idCourse, idCoupon);
            if (entity == null) {
                log.error("ERROR, COUPONCOURSE NOT FOUND");
                throw new PasarelaPagosException("ERROR, COUPONCOURSE", HttpStatus.NOT_FOUND);
            }

            entity.setEstaActivo("N");

            CouponCourseDto dto = couponCourseMapper.entityTo(couponCourseRepository
                    .save(entity));
            log.info("SUCCESS DELETE COUPONCOURSE WITH ID: " + entity.getIdCouponCourse());
            return dto;
        } catch (MapperException exe) {
            log.error("ERROR MAPPING ENTITY FOR COUPON COURSE: " + idCoupon + " - " + idCourse);
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON COURSE: " + idCoupon + " - " + idCourse, exe);
        } catch (DataIntegrityViolationException de) {
            log.error("ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: " + idCoupon + " - " + idCourse);
            throw new DataIntegrityViolationException(
                    "ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: " + +idCoupon + " - " + idCourse);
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
        CouponCourseEntity couponCourseEntity = couponCourseRepository
                .findByCourseIdAndCouponId(couponCourseUpdate.getCourseId(), couponCourseUpdate.getCouponId());
        if (couponCourseEntity == null) {
            log.error("ERROR, COUPON COURSE NOT FOUND");
            throw new PasarelaPagosException("ERROR, COUPON COURSE NOT FOUND", HttpStatus.NOT_FOUND);
        } else {
            setCouponCourseUpdate(couponCourseEntity, couponCourseUpdate);
            try {
                CouponCourseDto couponCourseNew = couponCourseMapper
                        .entityTo(couponCourseRepository.save(couponCourseEntity));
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
    }

    /**
     * Method for set new Coupon Course
     * 
     * @param couponEntity
     * @param idCourse
     * @param personLimit
     * @return coupon course
     */
    public CouponCourseEntity setCouponCourse(CouponEntity couponEntity, String idCourse, int personLimit) {
        CouponCourseEntity couponCourseEntity = new CouponCourseEntity();
        couponCourseEntity.setCoupon(couponEntity);
        couponCourseEntity.setCourseId(idCourse);
        couponCourseEntity.setPersonLimit(personLimit);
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
        } else {
            List<CouponCourseListDto> listCouponCourseListDto = new ArrayList<>();
            for (CouponCourseEntity couponCourseEntity : listCouponCourse) {
                try {
                    listCouponCourseListDto.add(couponCourseMapper.entityCourseTo(couponCourseEntity));
                } catch (MapperException exe) {
                    log.error("ERROR MAPPING ENTITY FOR COUPON COURSE: " + couponCourseEntity.getIdCouponCourse());
                    throw new MapperException(
                            "ERROR MAPPING ENTITY FOR COUPON COURSE: " + couponCourseEntity.getIdCouponCourse(), exe);
                }
            }
            return listCouponCourseListDto;
        }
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
        if (couponCourse.getCourseIdNew() != null) {
            couponCourseEntity.setCourseId(String.valueOf(couponCourse.getCourseIdNew()));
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

        System.out.println("hallo");
        DatosSession datosSession = new DatosSession();
        couponCourseEntity.setEstaActivo("S");
        couponCourseEntity.setFechaActualizacion(new Date());
        try {
            couponCourseEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        CouponCourseDto couponCourseNew = couponCourseMapper
                .entityTo(couponCourseRepository.save(couponCourseEntity));
        log.info("SUCCESS UPDATE COUPON COURSE WITH ID: " + couponCourseEntity.getIdCouponCourse());
        return couponCourseNew;
    }

}
