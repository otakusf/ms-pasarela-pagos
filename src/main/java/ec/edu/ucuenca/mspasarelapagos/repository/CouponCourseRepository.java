package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CouponCourseRepository extends JpaRepository<CouponCourseEntity,Long> {
        @Query("FROM CouponCourseEntity c WHERE c.estaActivo = 'S' AND c.courseId = :courseId AND c.coupon = :coupon")
        CouponCourseEntity findByCourseIdAndCoupon(@Param("courseId") Long courseId,@Param("coupon") CouponEntity coupon);

        @Query(value = "SELECT * FROM coupon_course WHERE esta_Activo = 'S' AND course_id = :courseId AND coupon_id = :couponId", nativeQuery = true)
        CouponCourseEntity findByCourseIdAndCouponId(@Param("courseId") Long courseId,@Param("couponId") Long couponId);

        @Query(value = "SELECT * FROM coupon_course WHERE esta_Activo = 'S' AND coupon_id = :couponId", nativeQuery = true)
        List<CouponCourseEntity> listCouponCourseByCouponId(@Param("couponId") Long couponId);
}
