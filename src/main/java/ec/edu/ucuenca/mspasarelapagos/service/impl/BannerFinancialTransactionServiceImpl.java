package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransactionDetailsEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerFinancialTransactionRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BannerFinancialTransactionService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransactionDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class BannerFinancialTransactionServiceImpl implements BannerFinancialTransactionService {
    private final BannerFinancialTransactionRepository bannerFinancialTransactionRepository;
    private final PaymentTransactionDetailsService detailsService;

    @Override
    public List<BannerFinancialTransaction> getOutstandingDebtsByBannerId(String bannerId) {
        return bannerFinancialTransactionRepository.findByBannerIdAndBalanceGreaterThan(bannerId, 0.0);
    }

    @Override
    public double getTotalOutstandingDebtByBannerId(String bannerId) {
        return getOutstandingDebtsByBannerId(bannerId).stream()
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

    @Override
    public BannerFinancialTransaction generateDebt(String bannerId, String termCode, double amount) {
        PaymentTransactionDetailsEntity detail = detailsService.findAll().stream()
                .filter(d -> "C".equalsIgnoreCase(d.getTransactionType()))
                .findAny()
                .orElseThrow(() -> new IllegalStateException("No se encontró detalle con tipo 'C'"));

        BannerFinancialTransaction debt = BannerFinancialTransaction.builder()
                .bannerId(bannerId)
                .termCode(termCode)
                .amount(amount)
                .balance(amount)
                .description("Simulación de deuda")
                .paymentTransactionDetails(detail)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return bannerFinancialTransactionRepository.save(debt);
    }


    @Override
    public BannerFinancialTransaction payDebtByTransferNumber(Long transferNumber) {
        BannerFinancialTransaction debt = bannerFinancialTransactionRepository.findAll().stream()
                .filter(t -> t.getTransferNumber() != null && t.getTransferNumber().equals(transferNumber))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Deuda no encontrada para transferNumber: " + transferNumber));

        if (debt.getBalance() <= 0) {
            throw new IllegalStateException("La deuda ya está pagada");
        }

        PaymentTransactionDetailsEntity paymentDetail = detailsService.findAll().stream()
                .filter(d -> "PAEF".equalsIgnoreCase(d.getCodeTransaction()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No se encontró detalle con código 'PAEF'"));

        double amountPaid = debt.getBalance();

        String receiptNumber = "SIM-" + UUID.randomUUID();

        // actualizar la deuda a 0 y asignar receiptNumber
        debt.setBalance(0);
        debt.setUpdatedAt(LocalDateTime.now());
        debt.setReceiptNumber(receiptNumber);
        bannerFinancialTransactionRepository.save(debt);

        BannerFinancialTransaction payment = BannerFinancialTransaction.builder()
                .bannerId(debt.getBannerId())
                .termCode(debt.getTermCode())
                .amount(-amountPaid)
                .balance(0)
                .description("Simulación de pago completo")
                .paymentTransactionDetails(paymentDetail)
                .tranNumberPaid(debt.getTransferNumber())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .receiptNumber(receiptNumber)
                .build();

        return bannerFinancialTransactionRepository.save(payment);
    }


    @Override
    public BannerFinancialTransaction applyDiscount(String bannerId, String termCode, double discountAmount) {
        PaymentTransactionDetailsEntity detail = detailsService.findAll().stream()
                .filter(d -> d.getCodeTransaction().startsWith("DE")) // busca cualquier descuento
                .findAny()
                .orElseThrow(() -> new IllegalStateException("No se encontró detalle de descuento"));

        BannerFinancialTransaction discount = BannerFinancialTransaction.builder()
                .bannerId(bannerId)
                .termCode(termCode)
                .amount(-Math.abs(discountAmount))
                .balance(0)
                .description("Simulación de descuento")
                .paymentTransactionDetails(detail)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .receiptNumber("DISC-" + UUID.randomUUID())
                .build();

        return bannerFinancialTransactionRepository.save(discount);
    }
}
