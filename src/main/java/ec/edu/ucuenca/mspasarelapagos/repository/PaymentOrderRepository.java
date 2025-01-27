package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrderEntity, Long> {
}
