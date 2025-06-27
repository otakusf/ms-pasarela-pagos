package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransactionDetailsEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerFinancialTransactionRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentTransactionDetailsRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BannerFinancialTransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BannerFinancialTransactionServiceImpl implements BannerFinancialTransactionService {

    private final BannerFinancialTransactionRepository transactionRepository;
    private final PaymentTransactionDetailsRepository detailsRepository;

    public BannerFinancialTransactionServiceImpl(
            BannerFinancialTransactionRepository transactionRepository,
            PaymentTransactionDetailsRepository detailsRepository) {
        this.transactionRepository = transactionRepository;
        this.detailsRepository = detailsRepository;
    }

    @Override
    public BannerFinancialTransaction saveTransaction(BannerFinancialTransaction transaction) {
        // Verificar si el detalle de transacción existe
        if (transaction.getPaymentTransactionDetails() != null &&
                transaction.getPaymentTransactionDetails().getCodeTransaction() != null) {

            PaymentTransactionDetailsEntity detail = detailsRepository
                    .findByCodeTransaction(transaction.getPaymentTransactionDetails().getCodeTransaction())
                    .orElseThrow(() -> new RuntimeException("Transaction code not found"));

            transaction.setPaymentTransactionDetails(detail);
        }

        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setUpdatedAt(LocalDateTime.now());
        return transactionRepository.save(transaction);
    }

    @Override
    public List<BannerFinancialTransaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    @Override
    public BannerFinancialTransaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found with id: " + id));
    }

    @Override
    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }

    @Override
    public List<BannerFinancialTransaction> getTransactionsByBannerId(String bannerId) {
        return transactionRepository.findByBannerId(bannerId);
    }

    @Override
    public List<BannerFinancialTransaction> getTransactionsByTermCode(String termCode) {
        return transactionRepository.findByTermCode(termCode);
    }

    @Override
    public List<BannerFinancialTransaction> getTransactionsByDateRange(LocalDateTime start, LocalDateTime end) {
        return transactionRepository.findByCreatedAtBetween(start, end);
    }

    @Override
    public List<BannerFinancialTransaction> getTransactionsByTransactionCode(String code) {
        return transactionRepository.findByTransactionCode(code);
    }

    @Override
    public List<BannerFinancialTransaction> getPendingTransactions(double minBalance) {
        return transactionRepository.findByBalanceGreaterThan(minBalance);
    }

    @Override
    public List<BannerFinancialTransaction> getStudentTransactionsByTerm(String bannerId, String termCode) {
        return transactionRepository.findByBannerIdAndTermCode(bannerId, termCode);
    }

    @Override
    public BannerFinancialTransaction updateTransaction(Long id, BannerFinancialTransaction transaction) {
        BannerFinancialTransaction existing = getTransactionById(id);

        if (transaction.getAmount() != 0) {
            existing.setAmount(transaction.getAmount());
        }

        if (transaction.getBalance() != 0) {
            existing.setBalance(transaction.getBalance());
        }

        if (transaction.getTermCode() != null) {
            existing.setTermCode(transaction.getTermCode());
        }

        if (transaction.getDescription() != null) {
            existing.setDescription(transaction.getDescription());
        }

        if (transaction.getPaymentTransactionDetails() != null &&
                transaction.getPaymentTransactionDetails().getCodeTransaction() != null) {

            PaymentTransactionDetailsEntity detail = detailsRepository
                    .findByCodeTransaction(transaction.getPaymentTransactionDetails().getCodeTransaction())
                    .orElseThrow(() -> new RuntimeException("Transaction code not found"));

            existing.setPaymentTransactionDetails(detail);
        }

        existing.setUpdatedAt(LocalDateTime.now());
        return transactionRepository.save(existing);
    }
}
