package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class CouponCourseCreateDto {

    private Long idCouponCourse;
    @NotNull(message = "THE COUPON IS REQUIRED")
    @Min(value = 0, message = "THE COUPON ID MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE COUPON ID MUST BE INTEGER")
    private Long couponId;
    @NotNull(message = "THE COURSE IS REQUIRED")
    @Min(value = 0, message = "THE COURSE ID MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE COURSE ID MUST BE INTEGER")
    private Long courseId;
    @NotNull(message = "THE NUMBER PERSON LIMIT IS REQUIRED")
    @Min(value = 0, message = "THE PERSON LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 6, fraction = 0,message = "THE PERSON LIMIIT MUST BE A WHOLE NUMBER")
    private Integer personLimit;
}
