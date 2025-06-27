package ec.edu.ucuenca.mspasarelapagos.common.util.faker;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransactionDetailsEntity;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransactionDetailsService;

import java.time.LocalDateTime;
import java.util.*;

public class BannerFinancialTransactionFaker {

    private final PaymentTransactionDetailsService detailsService;

    public BannerFinancialTransactionFaker(PaymentTransactionDetailsService detailsService) {
        this.detailsService = detailsService;
    }

    public List<BannerFinancialTransaction> generateFakeTransactions(int count) {
        List<BannerFinancialTransaction> transactions = new ArrayList<>();
        Random random = new Random();
        LocalDateTime now = LocalDateTime.now();

        // 1. Obtener todos los detalles existentes desde el servicio
        List<PaymentTransactionDetailsEntity> existingDetails = detailsService.findAll();

        if (existingDetails.isEmpty()) {
            throw new IllegalStateException("No existen PaymentTransactionDetails en la base de datos");
        }

        String[] termCodes = {"202571", "202573", "202564", "202561", "202500", "202533", "202550"};
        String[] bannerIds = {
                "C00080561", "C00080563", "C00080592", "C00080595", "C00080598",
                // ... (tus bannerIds existentes)
        };

        for (int j = 0; j < count; j++) {
            String bannerId = bannerIds[random.nextInt(bannerIds.length)];
            int numTransactions = random.nextInt(5) + 1;

            for (int i = 0; i < numTransactions; i++) {
                BannerFinancialTransaction transaction = new BannerFinancialTransaction();

                // Seleccionar detalle existente aleatorio
                PaymentTransactionDetailsEntity detail = existingDetails.get(
                        random.nextInt(existingDetails.size()));

                transaction.setBannerId(bannerId);
                transaction.setTransferNumber(100000L + random.nextInt(900000));
                transaction.setTermCode(termCodes[random.nextInt(termCodes.length)]);
                transaction.setPaymentTransactionDetails(detail);
                transaction.setDescription(detail.getDescription());

                // Monto basado en el tipo de transacción
                double amount = generateAmountBasedOnCode(detail.getCodeTransaction());
                transaction.setAmount(amount);

                // Balance entre 20% y 100% del monto
                double balance = amount * (0.2 + 0.8 * random.nextDouble());
                transaction.setBalance(Math.round(balance * 100.0) / 100.0);

                // Fechas aleatorias
                LocalDateTime created = now.minusDays(random.nextInt(30));
                transaction.setCreatedAt(created);
                transaction.setUpdatedAt(created.plusHours(random.nextInt(48)));

                transactions.add(transaction);
            }
        }

        return transactions;
    }

    private double generateAmountBasedOnCode(String code) {
        Random random = new Random();
        if (code.startsWith("MAT")) return 100 + (2000 - 100) * random.nextDouble();
        if (code.startsWith("AR")) return 500 + (5000 - 500) * random.nextDouble();
        if (code.startsWith("PA")) return 50 + (3000 - 50) * random.nextDouble();
        return 10 + (1000 - 10) * random.nextDouble();
    }
}
