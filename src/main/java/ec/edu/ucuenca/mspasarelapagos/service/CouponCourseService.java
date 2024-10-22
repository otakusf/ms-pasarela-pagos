package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseListDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseUpdateDto;

import java.util.List;

public interface CouponCourseService {

    public CouponCourseDto createCouponCourse(CouponCourseCreateDto couponCourse);

    public CouponCourseDto updateCouponCourse(CouponCourseUpdateDto couponCourse);

    public List<CouponCourseListDto> listCouponCourseByCoupon(Long idCoupon);
}
