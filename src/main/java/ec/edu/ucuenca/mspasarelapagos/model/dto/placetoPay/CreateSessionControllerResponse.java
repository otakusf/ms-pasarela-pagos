package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateSessionControllerResponse {
    private Long requestId;
    private String processUrl;
}
