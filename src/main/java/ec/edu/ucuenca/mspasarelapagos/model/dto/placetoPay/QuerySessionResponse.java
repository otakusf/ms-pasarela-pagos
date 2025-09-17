package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuerySessionResponse {
    private Long requestId;
    private Status status;

    // request: RedirectRequest (estructura anidada grande; la dejamos abierta)
    private Map<String, Object> request;

    // payment: puede venir como ARRAY o como un solo objeto. Lo tipamos como lista.
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<Map<String, Object>> payment;

    // subscription: SubscriptionResponse (si aplica), también libre
    private Map<String, Object> subscription;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Status {
        // APPROVED | PENDING | REJECTED | APPROVED_PARTIAL | PARTIAL_EXPIRED | FAILED
        private String status;
        private String reason;
        private String message;
        private String date;
    }
}
