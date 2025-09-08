package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthRequest {
    private String login;
    private String tranKey;
    private String nonce;
    private String seed;
}

