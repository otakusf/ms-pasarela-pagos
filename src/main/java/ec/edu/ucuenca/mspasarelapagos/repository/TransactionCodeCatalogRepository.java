package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.TransactionCodeCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionCodeCatalogRepository extends JpaRepository<TransactionCodeCatalog, Long> {
    // Buscar por código de catálogo
    Optional<TransactionCodeCatalog> findByCodeCatalog(String codeCatalog);

    // Verificar si un código existe
    boolean existsByCodeCatalog(String codeCatalog);

    List<TransactionCodeCatalog> findByCodeCatalogIn(List<String> codes);
}