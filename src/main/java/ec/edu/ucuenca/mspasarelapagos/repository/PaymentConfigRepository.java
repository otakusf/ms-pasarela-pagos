package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentConfigEntity;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Class repository of BankAccountEntity
 * 
 * @version 1.0
 */
public interface PaymentConfigRepository extends
        JpaRepository<PaymentConfigEntity, Long> {

    // PaymentConfigEntity findByPaymentEntity();

}
