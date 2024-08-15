package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentCouponRepository extends JpaRepository<PaymentCouponEntity,Long> {
}
