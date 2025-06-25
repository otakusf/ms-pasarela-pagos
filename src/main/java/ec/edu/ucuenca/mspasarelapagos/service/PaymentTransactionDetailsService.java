package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransactionDetailsDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransactionDetailsEntity;

import java.util.List;
import java.util.Optional;

public interface PaymentTransactionDetailsService {
    PaymentTransactionDetailsEntity create(PaymentTransactionDetailsDto dto);
    List<PaymentTransactionDetailsEntity> findAll();
    Optional<PaymentTransactionDetailsEntity> findById(Long id);
    Optional<PaymentTransactionDetailsEntity> findByCode(String code);
    List<PaymentTransactionDetailsEntity> findByCatalog(String catalogCode);
    PaymentTransactionDetailsEntity update(Long id, PaymentTransactionDetailsDto dto);
    void delete(Long id);
    List<PaymentTransactionDetailsEntity> createBatch(List<PaymentTransactionDetailsDto> dtos);
}
