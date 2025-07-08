package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;

import java.util.List;

public interface BannerFinancialTransactionService {
    /**
     * Obtiene todas las deudas pendientes (balance > 0) para un bannerId específico.
     *
     * @param bannerId El ID de Banner de la persona.
     * @return Una lista de BannerFinancialTransaction que representan deudas.
     */
    List<BannerFinancialTransaction> getOutstandingDebtsByBannerId(String bannerId);

    /**
     * Calcula la suma total de las deudas pendientes para un bannerId específico.
     *
     * @param bannerId El ID de Banner de la persona.
     * @return El monto total de las deudas.
     */
    double getTotalOutstandingDebtByBannerId(String bannerId);

    List<BannerFinancialTransaction> getTransactionsTypeCWithoutReceiptByBannerId(String bannerId);

    /**
     * Obtiene todos los descuentos aplicados a un estudiante según su bannerId.
     *
     * @param bannerId El ID de Banner de la persona.
     * @return Una lista de transacciones que representan descuentos.
     */
    List<BannerFinancialTransaction> getDiscountsByBannerId(String bannerId);

    BannerFinancialTransaction generateDebt(String bannerId, String termCode, double amount);

    BannerFinancialTransaction payDebtByTransferNumber(Long debtId);

    BannerFinancialTransaction applyDiscount(String bannerId, String termCode, double discountAmount);
}
