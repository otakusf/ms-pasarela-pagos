package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransactionDetailsDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransactionDetailsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TransactionCodeCatalog;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentTransactionDetailsRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransactionDetailsService;
import ec.edu.ucuenca.mspasarelapagos.service.TransactionCodeCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentTransactionDetailsServiceImpl implements PaymentTransactionDetailsService {
    private final PaymentTransactionDetailsRepository repository;
    private final TransactionCodeCatalogService catalogService;

    @Override
    public PaymentTransactionDetailsEntity create(PaymentTransactionDetailsDto dto) {
        if (repository.existsByCodeTransaction(dto.getCodeTransaction())) {
            throw new RuntimeException("El código de transacción ya existe");
        }

        TransactionCodeCatalog catalog = catalogService.findByCode(dto.getCatalogCode())
                .orElseThrow(() -> new RuntimeException("Catálogo no encontrado"));

        PaymentTransactionDetailsEntity entity = PaymentTransactionDetailsEntity.builder()
                .codeTransaction(dto.getCodeTransaction())
                .description(dto.getDescription())
                .transactionType(dto.getTransactionType())
                .transactionPriority(dto.getTransactionPriority())
                .category(catalog)
                .build();

        return repository.save(entity);
    }

    @Override
    public List<PaymentTransactionDetailsEntity> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<PaymentTransactionDetailsEntity> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<PaymentTransactionDetailsEntity> findByCode(String code) {
        return repository.findByCodeTransaction(code);
    }

    @Override
    public List<PaymentTransactionDetailsEntity> findByCatalog(String catalogCode) {
        return repository.findByCategory_CodeCatalog(catalogCode);
    }

    @Override
    public PaymentTransactionDetailsEntity update(Long id, PaymentTransactionDetailsDto dto) {
        PaymentTransactionDetailsEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Detalle de transacción no encontrado"));

        if (!entity.getCodeTransaction().equals(dto.getCodeTransaction()) &&
                repository.existsByCodeTransaction(dto.getCodeTransaction())) {
            throw new RuntimeException("El nuevo código de transacción ya existe");
        }

        TransactionCodeCatalog catalog = catalogService.findByCode(dto.getCatalogCode())
                .orElseThrow(() -> new RuntimeException("Catálogo no encontrado"));

        entity.setCodeTransaction(dto.getCodeTransaction());
        entity.setDescription(dto.getDescription());
        entity.setTransactionType(dto.getTransactionType());
        entity.setTransactionPriority(dto.getTransactionPriority());
        entity.setCategory(catalog);

        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        PaymentTransactionDetailsEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Detalle de transacción no encontrado"));

        if (!entity.getBannerFinancialTransactions().isEmpty()) {
            throw new RuntimeException("No se puede eliminar, tiene transacciones asociadas");
        }

        repository.delete(entity);
    }
}
