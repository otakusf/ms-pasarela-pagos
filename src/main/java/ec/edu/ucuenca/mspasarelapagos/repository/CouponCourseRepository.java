package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Class repository of coupon course
 * 
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */
public interface CouponCourseRepository extends JpaRepository<CouponCourseEntity, Long> {
        /**
         * Method for find coupon course by course id and coupon
         * 
         * @param courseId
         * @param coupon
         * @return
         */
        @Query("FROM CouponCourseEntity c WHERE c.estaActivo = 'S' AND c.product = :product AND c.coupon = :coupon")
        CouponCourseEntity findByCourseIdAndCoupon(@Param("product") ProductVirtualKeyEntity product,
                        @Param("coupon") CouponEntity coupon);

        /**
         * Method for find coupon course by course id and coupon id
         * 
         * @param productId
         * @param couponId
         * @return coupon course entity
         */
        @Query(value = "SELECT * FROM coupon_course WHERE esta_Activo = 'S' AND product_id = :productId AND coupon_id = :couponId", nativeQuery = true)
        CouponCourseEntity findByCourseIdAndCouponId(@Param("productId") Long productId,
                        @Param("couponId") Long couponId);

        @Query(value = "SELECT * FROM coupon_course WHERE product_id = :productId AND coupon_id = :couponId", nativeQuery = true)
        CouponCourseEntity findByCourseIdAndCouponIdWithoutActive(@Param("productId") Long productId,
                        @Param("couponId") Long couponId);

        /**
         * Method for return list coupon course by coupon id
         * 
         * @param couponId
         * @return list coupon course entity
         */
        @Query(value = "SELECT * FROM coupon_course WHERE esta_Activo = 'S' AND coupon_id = :couponId", nativeQuery = true)
        List<CouponCourseEntity> listCouponCourseByCouponId(@Param("couponId") Long couponId);

        @Query(value = """
                        SELECT
                        	co.*
                        FROM coupon_course co
                        join coupon c
                        on c.id_coupon = co.coupon_id
                        WHERE
                        	c.esta_activo = 'S'
                        	and
                        	NOW() between c.valid_from and c.valid_to
                        	and
                        	co.esta_Activo = 'S'
                        	AND
                        	co.product_id = :productId
                        	AND
                        	co.auto_apply
                        order by c.discount_percentage desc
                            """, nativeQuery = true)
        List<CouponCourseEntity> listAutoCouponCourseByProductIdAndCouponId(@Param("productId") Long productId);
}
