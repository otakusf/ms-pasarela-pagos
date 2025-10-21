package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio para acceder a los datos de las transacciones financieras.
 * Extiende JpaRepository para obtener operaciones CRUD básicas y define
 * métodos de consulta personalizados para búsquedas específicas.
 */
@Repository
public interface FinancialTransactionRepository extends JpaRepository<BannerFinancialTransaction, Long> {
}
