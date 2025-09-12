package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuerySessionResponse {
    private Long requestId;
    private Status status;

    // request: RedirectRequest (estructura anidada grande; la dejamos abierta)
    private Map<String, Object> request;

    // payment: Transaction (no lista). Puede ser null.
    private Map<String, Object> payment;

    // subscription: SubscriptionResponse (si aplica), también libre
    private Map<String, Object> subscription;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Status {
        private String status;   // APPROVED | PENDING | REJECTED | APPROVED_PARTIAL | PARTIAL_EXPIRED | FAILED
        private String reason;
        private String message;
        private String date;
    }
}
