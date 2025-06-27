package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;

import java.time.LocalDateTime;
import java.util.List;

public interface BannerFinancialTransactionService {
    BannerFinancialTransaction saveTransaction(BannerFinancialTransaction transaction);
    List<BannerFinancialTransaction> getAllTransactions();
    BannerFinancialTransaction getTransactionById(Long id);
    void deleteTransaction(Long id);
    List<BannerFinancialTransaction> getTransactionsByBannerId(String bannerId);
    List<BannerFinancialTransaction> getTransactionsByTermCode(String termCode);
    List<BannerFinancialTransaction> getTransactionsByDateRange(LocalDateTime start, LocalDateTime end);
    List<BannerFinancialTransaction> getTransactionsByTransactionCode(String code);
    List<BannerFinancialTransaction> getPendingTransactions(double minBalance);
    List<BannerFinancialTransaction> getStudentTransactionsByTerm(String bannerId, String termCode);
    BannerFinancialTransaction updateTransaction(Long id, BannerFinancialTransaction transaction);
}
