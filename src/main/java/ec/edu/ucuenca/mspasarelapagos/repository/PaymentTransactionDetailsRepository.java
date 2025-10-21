package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransactionDetailsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTransactionDetailsRepository extends JpaRepository<PaymentTransactionDetailsEntity, Long> {
    Optional<PaymentTransactionDetailsEntity> findByCodeTransaction(String codeTransaction);
    boolean existsByCodeTransaction(String codeTransaction);

    List<PaymentTransactionDetailsEntity> findByTransactionCodeCatalog_CatalogCode(String catalogCode);

    List<PaymentTransactionDetailsEntity> findByCodeTransactionIn(List<String> codes);
}