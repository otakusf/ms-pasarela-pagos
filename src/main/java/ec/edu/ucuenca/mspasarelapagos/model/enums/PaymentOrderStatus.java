package ec.edu.ucuenca.mspasarelapagos.model.enums;

public enum PaymentOrderStatus {
    PENDING,    // Orden de pago pendiente
    COMPLETED,  // Orden de pago completada
    CANCELED,  // Orden de pago cancelada
    EXPIRED,     // Orden de pago expirada
    REVERSED,    // Orden de pago revertida
    REVIEW,    // Orden de pago revisada
    REJECTED,  // Orden de pago rechazada
    ON_APPEAL, // Orden de pago en apelación
    APPEAL_UNDER_REVIEW, //Orden de pago en revisión apelacion
}
