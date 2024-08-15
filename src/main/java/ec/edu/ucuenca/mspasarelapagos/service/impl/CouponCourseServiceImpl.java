package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponCourseMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.CouponCourse;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.service.CouponCourseService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jvnet.hk2.annotations.Service;

import java.util.Date;

@RequiredArgsConstructor
@Service
@Slf4j
public class CouponCourseServiceImpl implements CouponCourseService {

    private final CouponCourseRepository couponCourseRepository;
    private final CouponRepository couponRepository;
    private final CouponCourseMapper couponCourseMapper;

    @Override
    public CouponCourse createCouponCourse(Long idCoupon, Long idCourse) {
        try {
            CouponEntity couponEntity= couponRepository.findByIdCoupon(idCoupon);
            CouponCourseEntity couponCourseEntity=new CouponCourseEntity();
            DatosSession datosSession=new DatosSession();
            couponCourseEntity.setCoupon(couponEntity);
            couponCourseEntity.setCourseId(idCourse);
            couponCourseEntity.setFechaCreacion(new Date());
            couponCourseEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            couponCourseEntity.setEstaActivo("S");
            CouponCourse couponCourseNew=couponCourseMapper.entityTo(couponCourseRepository.save(couponCourseEntity));
            log.info("SUCCESS CREATE COUPON COURSE WITH ID: "+couponCourseNew.getId());
            return couponCourseNew;
        }catch (UCuencaException e){
            throw new RuntimeException(e);
        }
    }

}
