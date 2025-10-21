package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TransactionCatalogDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TransactionCodeCatalog;

import java.util.List;
import java.util.Optional;

public interface TransactionCodeCatalogService {
    TransactionCodeCatalog create(TransactionCatalogDTO catalog);
    List<TransactionCodeCatalog> findAll();
    Optional<TransactionCodeCatalog> findById(Long id);
    Optional<TransactionCodeCatalog> findByCode(String codeCatalog);
    TransactionCodeCatalog update(Long id, TransactionCatalogDTO updatedCatalog);
    void delete(Long id);
    List<TransactionCodeCatalog> createBatch(List<TransactionCatalogDTO> catalogs);
    List<TransactionCodeCatalog> findByCodeIn(List<String> codes);
}
