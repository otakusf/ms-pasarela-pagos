package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;

public interface CouponCourseService {

    public CouponCourseDto createCouponCourse(CouponCourseCreateDto couponCourse);

    //CouponDto validCoupon(Long idCourse, String codeCoupon);
}
