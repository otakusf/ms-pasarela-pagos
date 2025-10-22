package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseListDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseUpdateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;

import java.util.List;
import java.util.Map;

/**
 * Class service to Coupon course
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface CouponCourseService {

    /**
     * Method to create a CouponCourse
     * 
     * @param couponCourse the data transfer object containing the information to
     *                     create a CouponCourse
     * @return CouponCourseDto the created CouponCourse
     */
    public CouponCourseDto createCouponCourse(CouponCourseCreateDto couponCourse);

    /**
     * Method logical delete a CouponCourse
     */
    // public CouponCourseDto deleteCouponCourse(Long idCoupon, Long idOrigin,
    // Map<String, Object> keyBody);
    public CouponCourseDto deleteCouponCourse(Long idCoupon, Long idOrigin, ProductVirtualKeyBodyDTO keyBody);

    /**
     * Method to update a CouponCourse
     * 
     * @param couponCourse the data transfer object containing the updated
     *                     information for a CouponCourse
     * @return CouponCourseDto the updated CouponCourse
     */
    public CouponCourseDto updateCouponCourse(CouponCourseUpdateDto couponCourse);

    /**
     * Method to list CouponCourses by Coupon ID
     * 
     * @param idCoupon the ID of the Coupon to list CouponCourses for
     * @return List<CouponCourseListDto> the list of CouponCourses for the given
     *         Coupon ID
     */
    public List<CouponCourseListDto> listCouponCourseByCoupon(Long idCoupon);
}
