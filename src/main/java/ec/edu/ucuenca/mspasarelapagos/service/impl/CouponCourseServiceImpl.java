package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponCourseMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.service.CouponCourseService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Date;

@RequiredArgsConstructor
@Service
@Slf4j
@Transactional
public class CouponCourseServiceImpl implements CouponCourseService {

    private final CouponCourseRepository couponCourseRepository;
    private final CouponRepository couponRepository;
    private final CouponCourseMapper couponCourseMapper;
    private final CouponMapper couponMapper;

    @Override
    public CouponCourseDto createCouponCourse(CouponCourseCreateDto couponCourse) {
        try {
            CouponEntity couponEntity= couponRepository.findByIdCoupon(couponCourse.getCouponId());
            if(couponEntity==null){
                log.error("ERROR, COUPON NOT FOUND ");
                throw new PasarelaPagosException("ERROR, COUPON NOT FOUND ", HttpStatus.NOT_FOUND);
            }
            DatosSession datosSession=new DatosSession();
            CouponCourseDto couponCourseNew= null;
            try {
                couponCourseNew = couponCourseMapper.entityTo(couponCourseRepository.save(setCouponCourse(couponEntity,couponCourse.getCourseId(),datosSession.recuperaUsuario())));
            } catch (Exception e) {
                log.error(e.getMessage());
                throw new RuntimeException(e);
            }
            log.info("SUCCESS CREATE COUPON COURSE WITH ID: "+couponCourseNew.getIdCouponCourse());
            return couponCourseNew;
        }catch (MapperException exe){
            log.error("ERROR MAPPING ENTITY FOR COUPON COURSE: "+couponCourse.getCouponId());
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON COURSE: " + couponCourse.getCouponId(), exe);
        }catch (DataIntegrityViolationException de){
            log.error("ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: "+couponCourse.getCouponId());
            throw new DataIntegrityViolationException("ERROR DATA INTEGRITY VIOLATION EXCEPTION FOR COUPON COURSE: " + couponCourse.getCouponId());
        }
    }

    public CouponCourseEntity setCouponCourse(CouponEntity couponEntity, Long idCourse, String usuario){
        CouponCourseEntity couponCourseEntity=new CouponCourseEntity();
        couponCourseEntity.setCoupon(couponEntity);
        couponCourseEntity.setCourseId(idCourse);
        couponCourseEntity.setFechaCreacion(new Date());
        couponCourseEntity.setUsuarioCreacion(usuario);
        couponCourseEntity.setEstaActivo("S");
        return couponCourseEntity;
    }

//    @Override
//    public CouponDto validCoupon(Long idCourse, String codeCoupon) {
//        CouponEntity cuopon=couponRepository.findByCodeAndCouponValid(codeCoupon);
//        if(cuopon==null){
//            log.error("ERROR, COUPON NOT FOUND ");
//            throw new PasarelaPagosException("ERROR, COUPON NOT FOUND ", HttpStatus.NOT_FOUND);
//        }
//        CouponCourseEntity couponCourseEntity=couponCourseRepository.findByCourseIdAndCoupon_Id(cuopon.getIdCoupon(),idCourse);
//        if(couponCourseEntity==null){
//            log.error("ERROR, COUPON NOT FOUND ");
//            throw new PasarelaPagosException("ERROR, COUPON NOT FOUND ", HttpStatus.NOT_FOUND);
//        }
//        return couponMapper.entityTo(cuopon);
//    }
}
