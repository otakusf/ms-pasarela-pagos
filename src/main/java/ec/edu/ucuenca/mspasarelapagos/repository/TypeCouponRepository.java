package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.TypeCouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TypeCouponRepository extends JpaRepository<TypeCouponEntity,Long> {

        TypeCouponEntity findByDescription(String description);

        TypeCouponEntity findByIdTypeCoupon(Long idTypeCoupon);
}
