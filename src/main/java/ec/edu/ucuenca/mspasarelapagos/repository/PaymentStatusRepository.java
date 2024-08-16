package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PaymentStatusRepository extends JpaRepository<PaymentStatusEntity,Long> {

    PaymentStatusEntity findByIdPaymentStatus(Long idPaymentStatus);

    PaymentStatusEntity findByStatusName(String statusName);

}
