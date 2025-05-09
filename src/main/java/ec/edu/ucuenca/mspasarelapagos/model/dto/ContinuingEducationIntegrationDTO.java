package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.RequiredArgsConstructor;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class ContinuingEducationIntegrationDTO {

    @NotNull
    private Long paymentOrderId;
}
