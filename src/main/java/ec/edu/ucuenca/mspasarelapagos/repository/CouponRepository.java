package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CouponRepository extends JpaRepository<CouponEntity,Long> {

    CouponEntity findByIdCoupon(Long idCoupon);

    @Query("FROM CouponEntity c WHERE c.code = :code AND c.estaActivo = 'S' AND CURRENT_DATE >= c.validFrom AND CURRENT_DATE <= c.validTo AND c.status=TRUE")
    CouponEntity findByCodeAndCouponValid(@Param("code") String code);
}
