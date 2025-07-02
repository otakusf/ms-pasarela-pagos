package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BannerFinancialTransactionRepository extends JpaRepository<BannerFinancialTransaction, Long> {

    /**
     * Busca todas las transacciones financieras asociadas a un bannerId específico
     * y que aún tienen un balance pendiente (mayor a 0).
     *
     * @param bannerId El ID de Banner de la persona.
     * @return Una lista de BannerFinancialTransaction que representan deudas.
     */
    List<BannerFinancialTransaction> findByBannerIdAndBalanceGreaterThan(String bannerId, double balance);

    /**
     * Busca todas las transacciones financieras asociadas a un bannerId específico,
     * ordenadas por fecha de creación descendente.
     * Esto podría ser útil para ver el historial completo de transacciones de una persona.
     *
     * @param bannerId El ID de Banner de la persona.
     * @return Una lista de BannerFinancialTransaction.
     */
    List<BannerFinancialTransaction> findByBannerIdOrderByCreatedAtDesc(String bannerId);

    @Query(value = """
        SELECT bft.*
        FROM banner_financial_transactions bft
        INNER JOIN payment_transaction_details ptd ON bft.payment_details_id = ptd.id
        WHERE ptd.transaction_type = 'C'
        AND bft.receipt_number IS NULL
        AND bft.banner_id = :bannerId
        """, nativeQuery = true)
    List<BannerFinancialTransaction> findPendingChargesNativeByBannerId(@Param("bannerId") String bannerId);


    @Query("""
        SELECT bft
        FROM BannerFinancialTransaction bft
        JOIN bft.paymentTransactionDetails ptd
        WHERE ptd.codeTransaction IN (:discountCodes)
        AND bft.bannerId = :bannerId
    """)
    List<BannerFinancialTransaction> findDiscountsByBannerId(
            @Param("bannerId") String bannerId,
            @Param("discountCodes") List<String> discountCodes
    );
}
