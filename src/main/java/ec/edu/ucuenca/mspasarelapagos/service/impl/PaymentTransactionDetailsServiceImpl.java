package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransactionDetailsDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransactionDetailsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TransactionCodeCatalog;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentTransactionDetailsRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransactionDetailsService;
import ec.edu.ucuenca.mspasarelapagos.service.TransactionCodeCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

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
                .transactionCodeCatalog(catalog)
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
        return repository.findByTransactionCodeCatalog_CatalogCode(catalogCode);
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
        entity.setTransactionCodeCatalog(catalog);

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

    @Override
    @Transactional
    public List<PaymentTransactionDetailsEntity> createBatch(List<PaymentTransactionDetailsDto> dtos) {
        // Validar códigos duplicados en la lista de entrada
        Set<String> inputCodes = new HashSet<>();
        for (PaymentTransactionDetailsDto dto : dtos) {
            if (inputCodes.contains(dto.getCodeTransaction())) {
                throw new RuntimeException("Código duplicado en la lista de entrada: " + dto.getCodeTransaction());
            }
            inputCodes.add(dto.getCodeTransaction());
        }

        // Verificar si alguno de los códigos ya existe en la base de datos
        List<String> existingCodes = repository.findByCodeTransactionIn(inputCodes.stream().toList())
                .stream()
                .map(PaymentTransactionDetailsEntity::getCodeTransaction)
                .toList();

        if (!existingCodes.isEmpty()) {
            throw new RuntimeException("Los siguientes códigos ya existen: " + existingCodes);
        }

        // Pre-cargar todos los catálogos necesarios para optimización
        Set<String> catalogCodes = dtos.stream()
                .map(PaymentTransactionDetailsDto::getCatalogCode)
                .collect(Collectors.toSet());

        Map<String, TransactionCodeCatalog> catalogsMap = catalogService.findByCodeIn(catalogCodes.stream().toList())
                .stream()
                .collect(Collectors.toMap(
                        TransactionCodeCatalog::getCatalogCode,
                        catalog -> catalog));

        // Convertir DTOs a entidades
        List<PaymentTransactionDetailsEntity> entities = dtos.stream()
                .map(dto -> {
                    TransactionCodeCatalog catalog = catalogsMap.get(dto.getCatalogCode());
                    if (catalog == null) {
                        throw new RuntimeException("Catálogo no encontrado: " + dto.getCatalogCode());
                    }

                    return PaymentTransactionDetailsEntity.builder()
                            .codeTransaction(dto.getCodeTransaction())
                            .description(dto.getDescription())
                            .transactionType(dto.getTransactionType())
                            .transactionPriority(dto.getTransactionPriority())
                            .transactionCodeCatalog(catalog)
                            .build();
                })
                .toList();

        // Guardar todos los registros
        return repository.saveAll(entities);
    }
}
