package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuerySessionResponse {
    private Long requestId;
    private Status status;

    // Estructuras grandes: las dejamos flexibles por ahora
    private Map<String, Object> request;           // Info de la solicitud/redirección
    private List<Map<String, Object>> payment;     // Lista de pagos en la sesión
    private Map<String, Object> subscription;      // Si aplica

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Status {
        private String status;   // APPROVED | PENDING | REJECTED | APPROVED_PARTIAL | PARTIAL_EXPIRED
        private String reason;
        private String message;
        private String date;
    }
}
