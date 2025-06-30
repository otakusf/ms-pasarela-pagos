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

    public List<BannerFinancialTransaction> generateTransactionsWithBalances() {
        List<BannerFinancialTransaction> transactions = new ArrayList<>();
        Random random = new Random();
        LocalDateTime now = LocalDateTime.now();

        // 1. Obtener todos los detalles existentes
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

        String[] termCodes = {"202500", "202533", "202550", "202561", "202571", "202573", "202564"};

        // Mapa para trackear el balance actual de cada usuario
        Map<String, Double> balances = new HashMap<>();
        Arrays.stream(bannerIds).forEach(id -> balances.put(id, 0.0));

        // Nuevo: Mapa para trackear los cargos pendientes de cada usuario
        // Key: bannerId, Value: List de Map<String, Object> donde cada map tiene "detail" y "amount" del cargo
        Map<String, List<Map<String, Object>>> pendingCharges = new HashMap<>();
        Arrays.stream(bannerIds).forEach(id -> pendingCharges.put(id, new ArrayList<>()));


        // Separar detalles de transacciones en cargos (C) y pagos (otros)
        List<PaymentTransactionDetailsEntity> chargeDetails = allDetails.stream()
                .filter(d -> "C".equalsIgnoreCase(d.getTransactionType()))
                .toList();
        List<PaymentTransactionDetailsEntity> paymentDetails = allDetails.stream()
                .filter(d -> !"C".equalsIgnoreCase(d.getTransactionType()))
                .toList();

        for (String bannerId : bannerIds) {
            // Generar cargos iniciales para cada estudiante
            int initialCharges = random.nextInt(2) + 1; // 1 o 2 cargos iniciales
            for (int i = 0; i < initialCharges; i++) {
                if (chargeDetails.isEmpty()) continue;

                PaymentTransactionDetailsEntity detail = chargeDetails.get(random.nextInt(chargeDetails.size()));
                // Generar un monto para el cargo (siempre positivo y aumenta el balance)
                double amount = roundToTwoDecimals(generateAmountForCharge(detail.getCodeTransaction()));

                double currentBalance = balances.get(bannerId);
                double newBalance = roundToTwoDecimals(currentBalance + amount);
                balances.put(bannerId, newBalance);

                // Agregar el cargo a la lista de pendientes para este usuario
                Map<String, Object> chargeInfo = new HashMap<>();
                chargeInfo.put("detail", detail);
                chargeInfo.put("amount", amount);
                pendingCharges.get(bannerId).add(chargeInfo);

                transactions.add(createTransaction(bannerId, termCodes, detail, amount, newBalance, now, random));
            }

            // Luego, generar transacciones adicionales (pueden ser nuevos cargos o pagos de cargos existentes)
            int numAdditionalTransactions = random.nextInt(4) + 1; // 1 a 4 transacciones adicionales
            for (int i = 0; i < numAdditionalTransactions; i++) {
                double currentBalance = balances.get(bannerId);
                double newBalance;

                // Decidir si la próxima transacción es un nuevo cargo o un pago de un cargo existente
                // Priorizar pagos si hay cargos pendientes y el balance es positivo, o si el random lo indica
                if (!pendingCharges.get(bannerId).isEmpty() && (random.nextBoolean() || currentBalance > 500)) {
                    // Intentar realizar un pago completo de un cargo pendiente
                    if (paymentDetails.isEmpty()) continue;

                    // Seleccionar un cargo pendiente al azar
                    Map<String, Object> chargeToPayInfo = pendingCharges.get(bannerId).get(random.nextInt(pendingCharges.get(bannerId).size()));
                    PaymentTransactionDetailsEntity chargeDetail = (PaymentTransactionDetailsEntity) chargeToPayInfo.get("detail");
                    double paymentAmount = (double) chargeToPayInfo.get("amount");

                    // Usar un detalle de transacción de pago (ej. "PA")
                    PaymentTransactionDetailsEntity paymentDetail = paymentDetails.get(random.nextInt(paymentDetails.size()));

                    newBalance = roundToTwoDecimals(currentBalance - paymentAmount);
                    balances.put(bannerId, newBalance);

                    // Eliminar el cargo de la lista de pendientes (ya fue pagado)
                    pendingCharges.get(bannerId).remove(chargeToPayInfo);

                    transactions.add(createTransaction(bannerId, termCodes, paymentDetail, paymentAmount, newBalance, now, random));

                } else {
                    // Generar un nuevo cargo
                    if (chargeDetails.isEmpty()) continue;
                    PaymentTransactionDetailsEntity detail = chargeDetails.get(random.nextInt(chargeDetails.size()));
                    double amount = roundToTwoDecimals(generateAmountForCharge(detail.getCodeTransaction()));

                    currentBalance = balances.get(bannerId); // Re-obtener currentBalance por si cambió
                    newBalance = roundToTwoDecimals(currentBalance + amount);
                    balances.put(bannerId, newBalance);

                    // Agregar el nuevo cargo a la lista de pendientes
                    Map<String, Object> chargeInfo = new HashMap<>();
                    chargeInfo.put("detail", detail);
                    chargeInfo.put("amount", amount);
                    pendingCharges.get(bannerId).add(chargeInfo);

                    transactions.add(createTransaction(bannerId, termCodes, detail, amount, newBalance, now, random));
                }
            }
        }
        return transactions;
    }

    private BannerFinancialTransaction createTransaction(
            String bannerId, String[] termCodes, PaymentTransactionDetailsEntity detail,
            double amount, double newBalance, LocalDateTime now, Random random) {

        BannerFinancialTransaction transaction = new BannerFinancialTransaction();
        transaction.setBannerId(bannerId);
        transaction.setTransferNumber(100000L + random.nextInt(900000));
        transaction.setTermCode(termCodes[random.nextInt(termCodes.length)]);
        transaction.setPaymentTransactionDetails(detail);
        transaction.setDescription(detail.getDescription());
        transaction.setAmount(amount);
        transaction.setBalance(newBalance);

        LocalDateTime created = now.minusDays(random.nextInt(30))
                .minusHours(random.nextInt(24));
        transaction.setCreatedAt(created);
        transaction.setUpdatedAt(created.plusHours(random.nextInt(48)));
        return transaction;
    }

    // Nuevo método para generar montos específicos para cargos
    private double generateAmountForCharge(String code) {
        Random random = new Random();
        return switch (code.substring(0, 2)) {
            case "MA" -> 500 + (3000 - 500) * random.nextDouble(); // Matrículas
            case "AR" -> 100 + (1000 - 100) * random.nextDouble(); // Aranceles
            case "BE" -> 200 + (2000 - 200) * random.nextDouble(); // Becas (si se registran como cargo para luego ser descontadas)
            case "PE" -> 50 + (250 - 50) * random.nextDouble(); // Penalidades (si son cargos)
            default -> 50 + (500 - 50) * random.nextDouble();    // Otros cargos
        };
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
