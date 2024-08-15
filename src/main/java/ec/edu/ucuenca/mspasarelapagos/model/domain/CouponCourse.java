package ec.edu.ucuenca.mspasarelapagos.model.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class CouponCourse {

    private Long id;
    private Coupon coupon;
    private Long courseId;

}
