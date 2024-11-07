package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.TypeCouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Class repository of type coupon
 * @author mayra.llanos
 * @version 1.0
 */
public interface TypeCouponRepository extends JpaRepository<TypeCouponEntity,Long> {

        /**
         * Method to find a type coupon by description
         * @param description
         * @return type coupon
         */
        TypeCouponEntity findByDescription(String description);

        /**
         * Method to find a type coupon by id type coupon
         * @param idTypeCoupon
         * @return type coupon
         */
        TypeCouponEntity findByIdTypeCoupon(Long idTypeCoupon);
}
