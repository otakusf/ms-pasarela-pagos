package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BannerFinancialTransactionRepository extends JpaRepository<BannerFinancialTransaction, Long> {

    // Buscar transacciones por bannerId
    List<BannerFinancialTransaction> findByBannerId(String bannerId);

    // Buscar transacciones por código de término
    List<BannerFinancialTransaction> findByTermCode(String termCode);

    // Buscar transacciones por rango de fechas
    List<BannerFinancialTransaction> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Buscar transacciones por tipo de transacción
    @Query("SELECT t FROM BannerFinancialTransaction t WHERE t.paymentTransactionDetails.codeTransaction = :code")
    List<BannerFinancialTransaction> findByTransactionCode(@Param("code") String code);

    // Buscar transacciones con balance pendiente (balance > 0)
    List<BannerFinancialTransaction> findByBalanceGreaterThan(double amount);

    // Buscar transacciones por bannerId y término
    List<BannerFinancialTransaction> findByBannerIdAndTermCode(String bannerId, String termCode);
}
