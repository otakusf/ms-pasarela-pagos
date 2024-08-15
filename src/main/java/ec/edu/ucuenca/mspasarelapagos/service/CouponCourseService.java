package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.domain.CouponCourse;

public interface CouponCourseService {

    public CouponCourse createCouponCourse(Long idCoupon, Long idCourse);
}
