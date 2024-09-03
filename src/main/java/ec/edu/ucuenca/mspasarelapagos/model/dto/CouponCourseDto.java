package ec.edu.ucuenca.mspasarelapagos.model.domain;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class CouponCourse {

    private Long idCouponCourse;
    @NotNull(message = "THE COUPON IS REQUIRED")
    private Coupon coupon;
    @NotNull(message = "THE COURSE IS REQUIRED")
    private Long courseId;

}
