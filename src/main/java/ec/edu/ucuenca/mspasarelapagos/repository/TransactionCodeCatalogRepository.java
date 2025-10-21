package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.TransactionCodeCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionCodeCatalogRepository extends JpaRepository<TransactionCodeCatalog, Long> {
    Optional<TransactionCodeCatalog> findByCatalogCode(String catalogCode);
    boolean existsByCatalogCode(String catalogCode);
    List<TransactionCodeCatalog> findByCatalogCodeIn(List<String> codes);
}