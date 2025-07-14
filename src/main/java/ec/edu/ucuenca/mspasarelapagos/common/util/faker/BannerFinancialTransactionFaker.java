package ec.edu.ucuenca.mspasarelapagos.common.util.faker;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransactionDetailsEntity;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransactionDetailsService;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Collections;

@Repository
public class BannerFinancialTransactionFaker {

    private final PaymentTransactionDetailsService detailsService;
    private long receiptCounter = 1000L;
    private final Map<String, Long> transferNumberCounters;

    public BannerFinancialTransactionFaker(PaymentTransactionDetailsService detailsService) {
        this.detailsService = detailsService;
        this.transferNumberCounters = new HashMap<>();
    }

    public List<BannerFinancialTransaction> generateTransactionsWithBalances() {
        List<BannerFinancialTransaction> transactions = new ArrayList<>();
        Random random = new Random();
        LocalDateTime now = LocalDateTime.now();

        List<PaymentTransactionDetailsEntity> allDetails = detailsService.findAll();
        if (allDetails.isEmpty()) {
            throw new IllegalStateException("No existen PaymentTransactionDetails en la base de datos");
        }

        String[] bannerIds = {
                "C00027641", "C00032181", "C00039377", "C00046470", "C00021852", "C00011935", "C00026232", "C00025678",
                "C00053031", "C00128236", "C00055566", "C00058320", "C00039895", "C00095912", "C00011050", "C00013672",
                "C00053123", "C00053237", "C00055529", "C00055529", "C00055595", "C00056000", "C00056017", "C00056139",
                "C00056639", "C00057180", "C00057242", "C00057400", "C00057848", "C00058083", "C00058137", "C00058145",
                "C00058666", "C00053062", "C00053090", "C00053176", "C00053365", "C00053426", "C00055923", "C00056112",
                "C00026908", "C00056122", "C00056252", "C00056523", "C00056898", "C00057446", "C00057649", "C00058314",
                "C00058646", "C00020535", "C00058785", "C00058812", "C00029501", "C00110415", "C00110415", "C00059459",
                "C00059610", "C00059673", "C00059710"
        };
        String[] termCodes = {"202571", "202573", "202564", "202561", "202500","202533","202550"};

        // Seleccionar estudiantes que tendrán deudas (mitad aleatoria)
        Set<String> conDeuda = new HashSet<>();
        List<String> shuffled = new ArrayList<>(Arrays.asList(bannerIds));
        Collections.shuffle(shuffled);
        conDeuda.addAll(shuffled.subList(0, shuffled.size() / 2));

        Map<String, Double> balances = new HashMap<>();
        Map<String, List<BannerFinancialTransaction>> pendingCharges = new HashMap<>();

        for (String id : bannerIds) {
            balances.put(id, 0.0);
            transferNumberCounters.put(id, 0L);
            pendingCharges.put(id, new ArrayList<>());
        }

        List<PaymentTransactionDetailsEntity> chargeDetails = allDetails.stream()
                .filter(d -> "C".equalsIgnoreCase(d.getTransactionType()))
                .toList();
        List<PaymentTransactionDetailsEntity> paymentDetails = allDetails.stream()
                .filter(d -> !"C".equalsIgnoreCase(d.getTransactionType()))
                .toList();

        for (String bannerId : bannerIds) {
            String termCode = termCodes[random.nextInt(termCodes.length)];

            int numCargos = random.nextInt(3) + 1;
            for (int i = 0; i < numCargos; i++) {
                PaymentTransactionDetailsEntity chargeDetail = chargeDetails.get(random.nextInt(chargeDetails.size()));
                double amount = roundToTwoDecimals(generateAmountForCharge(chargeDetail.getCodeTransaction()));
                double newBalance = balances.get(bannerId) + amount;

                transferNumberCounters.computeIfPresent(bannerId, (k, v) -> v + 1);
                long transferNumber = transferNumberCounters.get(bannerId);

                BannerFinancialTransaction charge = createTransaction(
                        bannerId, termCode, chargeDetail, amount, newBalance, now, null, transferNumber, null
                );

                transactions.add(charge);
                balances.put(bannerId, newBalance);
                pendingCharges.get(bannerId).add(charge);
            }

            // Si está en la lista de con deuda, NO se generan pagos para algunos cargos
            if (conDeuda.contains(bannerId)) {
                continue;
            }

            int pagos = Math.min(random.nextInt(3) + 1, pendingCharges.get(bannerId).size());
            for (int i = 0; i < pagos; i++) {
                BannerFinancialTransaction chargeToPay = pendingCharges.get(bannerId).get(i);
                PaymentTransactionDetailsEntity paymentDetail = paymentDetails.get(random.nextInt(paymentDetails.size()));
                double amount = -chargeToPay.getAmount();
                double newBalance = balances.get(bannerId) + amount;

                transferNumberCounters.computeIfPresent(bannerId, (k, v) -> v + 1);
                long transferNumber = transferNumberCounters.get(bannerId);

                String receipt = generateReceiptNumber();

                BannerFinancialTransaction payment = createTransaction(
                        bannerId, termCode, paymentDetail, amount, newBalance, now.plusDays(1), receipt, transferNumber, chargeToPay.getTransferNumber()
                );

                chargeToPay.setReceiptNumber(receipt);
                chargeToPay.setBalance(0.0);

                transactions.add(payment);
                balances.put(bannerId, newBalance);
            }
        }

        return transactions;
    }

    private BannerFinancialTransaction createTransaction(String bannerId, String termCode,
                                                         PaymentTransactionDetailsEntity detail,
                                                         double amount, double balance,
                                                         LocalDateTime timestamp, String receiptNumber,
                                                         Long transferNumber, Long tranNumberPaid) {
        return BannerFinancialTransaction.builder()
                .bannerId(bannerId)
                .termCode(termCode)
                .paymentTransactionDetails(detail)
                .description(detail.getDescription())
                .amount(amount)
                .balance(balance)
                .receiptNumber(receiptNumber)
                .transferNumber(transferNumber)
                .tranNumberPaid(tranNumberPaid)
                .createdAt(timestamp)
                .updatedAt(timestamp.plusHours(1))
                .build();
    }

    private String generateReceiptNumber() {
        return "REC-" + (receiptCounter++);
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private double generateAmountForCharge(String codeTransaction) {
        return switch (codeTransaction) {
            case "ARTN" -> 173.25;
            case "DEAA" -> 57.75;
            default -> 100.00 + new Random().nextInt(100);
        };
    }
}
