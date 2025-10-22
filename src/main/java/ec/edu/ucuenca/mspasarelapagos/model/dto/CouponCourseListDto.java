package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * Class dto coupon course list by return only the required in the list.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class CouponCourseListDto {

    /**
     * id of coupon course
     */
    private Long idCouponCourse;
    /**
     * id of coupon
     */
    private Long couponId;
    /**
     * id of course
     */
    // private String productId;
    private ProductVirtualKeyBodyDTO product;

    private Boolean autoApply;
    /**
     * limit person by course and coupon
     */
    private Integer personLimit;

    private Boolean couponUsed;
}
