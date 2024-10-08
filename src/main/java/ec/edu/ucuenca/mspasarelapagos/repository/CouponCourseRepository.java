package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CouponCourseRepository extends JpaRepository<CouponCourseEntity,Long> {
        CouponCourseEntity findByCoupon(CouponEntity couponEntity);

        @Query("FROM CouponCourseEntity c WHERE c.courseId = :courseId AND c.coupon = :couponId")
        CouponCourseEntity findByCourseIdAndCouponId(@Param("courseId") Long courseId,@Param("couponId") Long couponId);
        
}
