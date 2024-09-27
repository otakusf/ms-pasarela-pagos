package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponCourseRepository extends JpaRepository<CouponCourseEntity,Long> {
        CouponCourseEntity findByCoupon(CouponEntity couponEntity);

       // CouponCourseEntity findByCourseIdAndCoupon_Id(Long courseId, Long couponId);
        
}
