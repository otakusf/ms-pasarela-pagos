package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CouponRepository extends JpaRepository<CouponEntity, Long> {

        /**
         * Method to find a coupon by code
         * 
         * @param code
         * @return CouponEntity
         */
        CouponEntity findByCode(String code);

        /**
         * Method to find a coupon by idCoupon
         * 
         * @param idCoupon
         * @return CouponEntity
         */
        // @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.status=TRUE and
        // c.idCoupon = :idCoupon AND CURRENT_DATE >= c.validFrom AND CURRENT_DATE <=
        // c.validTo")
        @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.status=TRUE and c.idCoupon = :idCoupon AND CURRENT_DATE >= FUNCTION('DATE',c.validFrom) AND CURRENT_DATE <= FUNCTION('DATE',c.validTo)")
        CouponEntity findByIdCoupon(@Param("idCoupon") Long idCoupon);

        // Sorry for the name, but this is used to fetch a coupon from the panel admin
        // and be able to update it
        @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.idCoupon = :idCoupon AND CURRENT_DATE >= FUNCTION('DATE',c.validFrom) AND CURRENT_DATE <= FUNCTION('DATE',c.validTo)")
        CouponEntity findByIdCouponAdmin(@Param("idCoupon") Long idCoupon);

        @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.idCoupon = :idCoupon")
        CouponEntity findByIdCouponWithoutVigentandStatus(@Param("idCoupon") Long idCoupon);

        /**
         * Method to find a coupon by idCoupon, regardless of the validity
         * 
         * @param idCoupon
         * @return couponEntity
         */
        @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.status=TRUE and c.idCoupon = :idCoupon")
        CouponEntity findByIdCouponWithoutVigent(@Param("idCoupon") Long idCoupon);

        /**
         * Method to find all active coupons
         * 
         * @return list of CouponEntity
         */
        @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.status=TRUE")
        List<CouponEntity> findAllActive();

        @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.origin.idOrigin = :originId ")
        List<CouponEntity> findAllByOrigin(Long originId);

        /**
         * Method to find a coupon by code and that is valid
         * 
         * @param code
         * @return couponEntity
         */
        @Query("FROM CouponEntity c WHERE c.code = :code AND c.estaActivo = 'S' AND CURRENT_DATE >= CAST(c.validFrom as DATE) AND CURRENT_DATE <= CAST(c.validTo as DATE) AND c.status=TRUE")
        CouponEntity findByCodeAndCouponValid(@Param("code") String code);

        @Query(nativeQuery = true, value = """
                        SELECT c.*
                        FROM coupon c
                        INNER JOIN coupon_course cc ON c.id_coupon = cc.product_id
                        WHERE c.code = :code
                          AND c.esta_activo = 'S'
                          AND CURRENT_DATE BETWEEN c.valid_from::DATE AND c.valid_to::DATE
                          AND c.status
                          AND c.type_coupon_id = :typeId
                          AND cc.product_id = :productId
                          AND cc.person_limite > 0
                        """)
        List<CouponEntity> findByProductIdAndTypeId(
                        @Param("productId") Long productId,
                        @Param("typeId") Long typeId);

}
