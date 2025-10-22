package ec.edu.ucuenca.mspasarelapagos.model.dto;

import java.util.Map;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * Class dto coupon course create dto by create new coupon course.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class CouponCourseCreateDto {

    /**
     * Id of the coupon course.
     */
    private Long idCouponCourse;
    /**
     * Id of the coupon by relation.
     */
    @NotNull(message = "THE COUPON IS REQUIRED")
    @Min(value = 0, message = "THE COUPON ID MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE COUPON ID MUST BE INTEGER")
    private Long couponId;
    /**
     * Id of the course to relate with coupon.
     */
    @NotNull(message = "THE PRODUCT IS REQUIRED")
    // private Map<String, Object> product;
    private ProductVirtualKeyBodyDTO product;

    @NotNull(message = "AN AUTOCONFIG IS REQUIRED")
    private Boolean autoApply;

    /**
     * Person limit of the coupon course by course.
     */
    @NotNull(message = "THE NUMBER PERSON LIMIT IS REQUIRED")
    @Min(value = 0, message = "THE PERSON LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 6, fraction = 0, message = "THE PERSON LIMIIT MUST BE A WHOLE NUMBER")
    private Integer personLimit;
}
