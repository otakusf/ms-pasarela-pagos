package ec.edu.ucuenca.mspasarelapagos.model.enums;

/**
 * Class enum for definition payment status
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public enum PaymentStatus {
    PENDING("Pago pendiente"),
    REVIEW("Pago en revisión"),
    REJECTED("Pago rechazado"),
    CANCELED("Pago cancelado por el usuario"),
    COMPLETED("Pago completado"),
    REVERSED("Pago reversado"),
    ON_APPEAL("Pago en apelación"),
    EXPIRED("Pago expirado"),
    APPEAL_UNDER_REVIEW("Pago en revisión apelación"),
    WAITING_CONFIRMATION("Pago esperando confirmación");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
