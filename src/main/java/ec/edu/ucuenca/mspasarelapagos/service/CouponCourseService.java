package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;

public interface CouponCourseService {

    public CouponCourseDto createCouponCourse(CouponCourseCreateDto couponCourse);

}
