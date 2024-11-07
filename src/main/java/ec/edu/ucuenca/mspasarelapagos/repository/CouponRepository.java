package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CouponRepository extends JpaRepository<CouponEntity, Long> {

    CouponEntity findByCode(String code);

    @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.status=TRUE and c.idCoupon = :idCoupon AND CURRENT_DATE >= c.validFrom AND CURRENT_DATE <= c.validTo")
    CouponEntity findByIdCoupon(@Param("idCoupon") Long idCoupon);

    @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.status=TRUE and c.idCoupon = :idCoupon")
    CouponEntity findByIdCouponWithoutVigent(@Param("idCoupon") Long idCoupon);

    @Query("FROM CouponEntity c WHERE c.estaActivo = 'S' and c.status=TRUE")
    List<CouponEntity> findAllActive();

    @Query("FROM CouponEntity c WHERE c.estaActivo = 'S'")
    List<CouponEntity> findAll();

    @Query("FROM CouponEntity c WHERE c.code = :code AND c.estaActivo = 'S' AND CURRENT_DATE >= c.validFrom AND CURRENT_DATE <= c.validTo AND c.status=TRUE")
    CouponEntity findByCodeAndCouponValid(@Param("code") String code);
}
