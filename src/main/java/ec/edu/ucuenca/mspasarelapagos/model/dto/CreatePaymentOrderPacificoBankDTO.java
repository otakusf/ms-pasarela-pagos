package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.UUID;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreatePaymentOrderPacificoBankDTO {
    @UUID(message = "Invalid ID format")
    @NotNull(message = "Payment IDs cannot be null")
    @NotEmpty(message = "Payment IDs cannot be empty")
    private String sessionId;

    @NotNull(message = "Payment IDs cannot be null")
    @NotEmpty(message = "Payment IDs cannot be empty")
    private List<String> paymentIds;

    @NotNull(message = "Identification cannot be null")
    private String identification;
}
