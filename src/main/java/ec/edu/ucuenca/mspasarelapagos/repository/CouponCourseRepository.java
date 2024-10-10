package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CouponCourseRepository extends JpaRepository<CouponCourseEntity,Long> {
        @Query("FROM CouponCourseEntity c WHERE c.estaActivo = 'S' AND c.courseId = :courseId AND c.coupon = :coupon")
        CouponCourseEntity findByCourseIdAndCouponId(@Param("courseId") Long courseId,@Param("coupon") CouponEntity coupon);
        
}
