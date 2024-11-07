package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * Class dto coupon course dto by return after created.
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class CouponCourseDto {

    /**
     * id of the coupon course.
     */
    private Long idCouponCourse;
    /**
     * id coupon for relation  with course.
     */
    @NotNull(message = "THE COUPON IS REQUIRED")
    @Min(value = 0, message = "THE COUPON MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE COUPON MUST BE INTEGER")
    private CouponDto coupon;
    /**
     * id course for relation with coupon
     */
    @NotNull(message = "THE COURSE IS REQUIRED")
    @Min(value = 0, message = "THE COURSE MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE COURSE MUST BE INTEGER")
    private Long courseId;
    /**
     * person limit of the coupon course by course.
     */
    @Min(value = 0, message = "THE PERSON LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 6, fraction = 0,message = "THE PERSON LIMIIT MUST BE A WHOLE NUMBER")
    private Integer personLimit;
}
