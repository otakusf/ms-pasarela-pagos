package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import ec.edu.ucuenca.mspasarelapagos.model.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for managing financial transactions
 */
public interface FinancialTransactionService {

    /**
     * Creates a new financial transaction
     * @param transaction the transaction to create
     * @return the created transaction
     */
    BannerFinancialTransaction createTransaction(BannerFinancialTransaction transaction);

    /**
     * Retrieves a transaction by its ID
     * @param id the transaction ID
     * @return the found transaction
     * @throws jakarta.persistence.EntityNotFoundException if not found
     */
    BannerFinancialTransaction getTransactionById(Long id);

    /**
     * Retrieves all transactions for a specific banner ID
     * @param bannerId the student's banner ID
     * @return list of transactions
     */
    List<BannerFinancialTransaction> getTransactionsByBannerId(String bannerId);

    /**
     * Retrieves transactions by banner ID and type
     * @param bannerId the student's banner ID
     * @param type the transaction type
     * @return filtered list of transactions
     */
    List<BannerFinancialTransaction> getTransactionsByBannerIdAndType(String bannerId, TransactionType type);

    /**
     * Retrieves transactions by banner ID and academic term
     * @param bannerId the student's banner ID
     * @param academicTerm the academic term (e.g., "2024-SPRING")
     * @return filtered list of transactions
     */
    List<BannerFinancialTransaction> getTransactionsByBannerIdAndTerm(String bannerId, String academicTerm);

    /**
     * Updates a transaction
     * @param id the transaction ID to update
     * @param transactionDetails the update details
     * @return the updated transaction
     * @throws jakarta.persistence.EntityNotFoundException if not found
     */
    BannerFinancialTransaction updateTransaction(Long id, BannerFinancialTransaction transactionDetails);

    /**
     * Deletes a transaction
     * @param id the transaction ID to delete
     */
    void deleteTransaction(Long id);

    /**
     * Calculates the current balance for a student
     * @param bannerId the student's banner ID
     * @return the current balance (positive = owes money, negative = credit)
     */
    BigDecimal calculateCurrentBalance(String bannerId);

    /**
     * Applies a payment to specific charges
     * @param bannerId the student's banner ID
     * @param paymentAmount the payment amount
     * @param chargeIds the charge IDs to apply payment to
     * @return list of updated transactions
     */
    List<BannerFinancialTransaction> applyPayment(String bannerId, BigDecimal paymentAmount, List<Long> chargeIds);

    /**
     * Gets transactions within a date range
     * @param bannerId the student's banner ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return filtered list of transactions
     */
    List<BannerFinancialTransaction> getTransactionsByDateRange(String bannerId, LocalDate startDate, LocalDate endDate);
}
