package ec.edu.ucuenca.mspasarelapagos.model.dto;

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
    private Long couponId;
    @NotNull(message = "THE COURSE IS REQUIRED")
    private Long courseId;

}
