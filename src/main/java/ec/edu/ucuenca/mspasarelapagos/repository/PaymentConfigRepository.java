package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentConfigEntity;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Class repository of BankAccountEntity
 * 
 * @version 1.0
 */
public interface PaymentConfigRepository extends
        JpaRepository<PaymentConfigEntity, Long> {
    Optional<PaymentConfigEntity> findByPayment(PaymentEntity payment);
}
