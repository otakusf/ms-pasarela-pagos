package ec.edu.ucuenca.mspasarelapagos.model.enums;

public enum PaymentOrderStatus {
    PENDING("PENDIENTE"),
    COMPLETED("COMPLETADO"),
    CANCELED("ANULADO POR EL USUARIO"),
    EXPIRED("EXPIRADO"),
    REVERSED("REVERTIDO"),
    REVIEW("EN REVISIÓN"), // Corrected: "REVISION" → "REVISIÓN" (accent needed)
    REJECTED("RECHAZADO"),
    ON_APPEAL("EN APELACIÓN"),
    APPEAL_UNDER_REVIEW("APELACIÓN EN REVISIÓN"),
    WAITING_CONFIRMATION("ESPERANDO CONFIRMACIÓN");

    private final String translation;

    PaymentOrderStatus(String translation) {
        this.translation = translation;
    }

    public String getTranslation() {
        return translation;
    }

    public static String getTranslation(PaymentOrderStatus status) {
        return status != null ? status.getTranslation() : null;
    }
}
