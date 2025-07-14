package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransactionDetailsDto {
    @NotBlank
    private String codeTransaction;

    @NotBlank
    private String description;

    @NotBlank
    private String transactionType;

    @NotBlank
    private String transactionPriority;

    @NotBlank
    private String catalogCode;
}
