package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportEmailDto {
    private Long idSupportEmail;
    private String email;
    private String recipientName;
    private Boolean allowUIDelete;
    private Long originId;
}
