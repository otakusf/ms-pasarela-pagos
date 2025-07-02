package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerFinancialTransactionRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BannerFinancialTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class BannerFinancialTransactionServiceImpl implements BannerFinancialTransactionService {
    private final BannerFinancialTransactionRepository bannerFinancialTransactionRepository;

    @Override
    public List<BannerFinancialTransaction> getOutstandingDebtsByBannerId(String bannerId) {
        return bannerFinancialTransactionRepository.findByBannerIdAndBalanceGreaterThan(bannerId, 0.0);
    }

    @Override
    public double getTotalOutstandingDebtByBannerId(String bannerId) {
        List<BannerFinancialTransaction> outstandingDebts = getOutstandingDebtsByBannerId(bannerId);

        // Sumamos los balances de todas las deudas pendientes
        return outstandingDebts.stream()
                .mapToDouble(BannerFinancialTransaction::getBalance)
                .sum();
    }

    @Override
    public List<BannerFinancialTransaction> getTransactionsTypeCWithoutReceiptByBannerId(String bannerId) {
        return bannerFinancialTransactionRepository.findPendingChargesNativeByBannerId(bannerId);
    }

    @Override
    public List<BannerFinancialTransaction> getDiscountsByBannerId(String bannerId) {
        List<String> codigosDescuento = List.of(
                "DETN", "DEPS", "DEID", "DEDS", "DEAA", "DEAB", "DWEC"
        );
        return bannerFinancialTransactionRepository.findDiscountsByBannerId(bannerId, codigosDescuento);
    }

}
