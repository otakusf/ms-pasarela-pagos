package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import ec.edu.ucuenca.mspasarelapagos.model.enums.TransactionType;
import ec.edu.ucuenca.mspasarelapagos.repository.FinancialTransactionRepository;
import ec.edu.ucuenca.mspasarelapagos.service.FinancialTransactionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FinancialTransactionServiceImpl implements FinancialTransactionService {


    @Override
    public BannerFinancialTransaction createTransaction(BannerFinancialTransaction transaction) {
        return null;
    }

    @Override
    public BannerFinancialTransaction getTransactionById(Long id) {
        return null;
    }

    @Override
    public List<BannerFinancialTransaction> getTransactionsByBannerId(String bannerId) {
        return List.of();
    }

    @Override
    public List<BannerFinancialTransaction> getTransactionsByBannerIdAndType(String bannerId, TransactionType type) {
        return List.of();
    }

    @Override
    public List<BannerFinancialTransaction> getTransactionsByBannerIdAndTerm(String bannerId, String academicTerm) {
        return List.of();
    }

    @Override
    public BannerFinancialTransaction updateTransaction(Long id, BannerFinancialTransaction transactionDetails) {
        return null;
    }

    @Override
    public void deleteTransaction(Long id) {

    }

    @Override
    public BigDecimal calculateCurrentBalance(String bannerId) {
        return null;
    }

    @Override
    public List<BannerFinancialTransaction> applyPayment(String bannerId, BigDecimal paymentAmount, List<Long> chargeIds) {
        return List.of();
    }

    @Override
    public List<BannerFinancialTransaction> getTransactionsByDateRange(String bannerId, LocalDate startDate, LocalDate endDate) {
        return List.of();
    }
}
