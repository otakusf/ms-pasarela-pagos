package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreatePayentOrderDTO {
    @NotNull(message = "Payment IDs cannot be null")
    @NotEmpty(message = "Payment IDs cannot be empty")
    private List<Long> paymentIds;

    @NotNull(message = "Identification cannot be null")
    private String identification;

    @NotNull(message = "NOTIFICATION EMAIL IS REQUIRED")
    private String notificationEmail;
}
