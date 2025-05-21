package ec.edu.ucuenca.mspasarelapagos.model.dto;

public record TransactionErrorResponse(
        String code,
        String message,
        String step) {
}
