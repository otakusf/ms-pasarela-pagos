package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
/**
 * Class dto coupon course dto by receive the data of the bill to be created.
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class CouponCourseUpdateDto {

    /**
     * id coupon of the coupon course to update
     */
    @NotNull(message = "THE ID COUPON IS REQUIRED")
    @Min(value = 0, message = "THE COUPON MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE COUPON MUST BE INTEGER")
    private Long couponId;
    /**
     * id course to update
     */
    @NotNull(message = "THE COURSE IS REQUIRED")
    @Min(value = 0, message = "THE COURSE MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE COURSE MUST BE INTEGER")
    private Long courseId;
    /**
     * id coupon to update
     */
    @Min(value = 0, message = "THE NEW COURSE MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE NEW COURSE MUST BE INTEGER")
    private Long courseIdNew;
    /**
     * person limit of the coupon course to update
     */
    @Min(value = 0, message = "THE PERSON LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 6, fraction = 0,message = "THE PERSON LIMIIT MUST BE A WHOLE NUMBER")
    private Integer personLimit;
}
