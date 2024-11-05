package ec.edu.ucuenca.mspasarelapagos.model.enums;

public enum PaymentStatus {
    PENDING("Pago pendiente"),
    REVIEW("Pago en revisión"),
    REJECTED("Pago rechazado"),
    COMPLETED("Pago completado");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
