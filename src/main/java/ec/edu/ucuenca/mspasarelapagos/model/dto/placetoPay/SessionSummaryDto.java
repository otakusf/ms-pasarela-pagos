package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder(toBuilder = true)
public class SessionSummaryDto {

    private Long requestId;

    // Estado global de la sesión/pago (Place to Pay)
    private String status;       // APPROVED, PENDING, REJECTED...
    private String statusReason; // "00"
    private String statusMsg;    // "Aprobada", etc.
    private String statusDate;   // ISO string

    // Identificadores / trazabilidad del pago
    private String reference;
    private String receipt;
    private String authorization;
    private Long internalReference;

    // Medio de pago
    private String paymentMethod;
    private String paymentMethodName;
    private String franchise;
    private String cardType;
    private String lastDigits;
    private Boolean onTest;

    // Montos
    private BigDecimal total;
    private String currency;
    private String subtotalLabel;
    private String feeLabel;
    private String feeVatLabel;

    // Pagador (opcional)
    private String payerDocument;
    private String payerDocumentType;
    private String payerName;
    private String payerSurname;
    private String payerEmail;
    private String payerMobile;

    // Útil para reabrir la sesión (test)
    private String processUrl;

    // ➕ Resultado del procesamiento interno (nunca null, valores seguros)
    private String internalProcessingStatus;   // COMPLETED | WAITING_CONFIRMATION | SKIPPED | ERROR
    private String internalProcessingMessage;  // detalle legible
}
