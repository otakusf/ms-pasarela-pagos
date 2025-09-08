package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSessionResponse {
    private P2PStatus status;
    private Long requestId;
    private String processUrl;
}
