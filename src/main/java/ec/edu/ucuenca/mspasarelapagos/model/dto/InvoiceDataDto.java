package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class InvoiceDataDto {
    private Long idPayment;
    @NotNull(message = "THE IDENTIFICATION TYPE ID IS REQUIRED")
    private Long identificationTypeId;
    @NotNull(message = "THE IDENTIFIER DOCUMENT IS REQUIRED")
    private String identifierDocument;
    @NotNull(message = "THE FULL CLIENT NAME IS REQUIRED")
    private String fullClientName;
    @NotNull(message = "THE ADDRESS IS REQUIRED")
    private String address;
    @NotNull(message = "THE PHONE NUMBER IS REQUIRED")
    private String phoneNumber;
    @NotNull(message = "THE EMAIL IS REQUIRED")
    private String email;
    @NotNull(message = "THE PAYMENT ID IS REQUIRED")
    private Long paymentId;
}
