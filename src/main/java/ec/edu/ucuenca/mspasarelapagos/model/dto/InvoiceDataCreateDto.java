package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class InvoiceDataCreateDto {
    private Long idInvoiceData;
    @NotNull(message = "THE IDENTIFICATION TYPE ID IS REQUIRED")
    private Long identificationTypeId;
    @NotNull(message = "THE IDENTIFIER DOCUMENT IS REQUIRED")
    @Pattern(regexp = "\\d{10}|\\d{13}", message = "Identification must be either 10 or 13 digits")
    private String identifierDocument;
    @NotNull(message = "THE FIRST NAME IS REQUIRED")
    private String firstName;
    private String secondName;
    @NotNull(message = "THE LAST NAME IS REQUIRED")
    private String lastName;
    @NotNull(message = "THE ADDRESS IS REQUIRED")
    private String address;
    @NotNull(message = "THE PHONE NUMBER IS REQUIRED")
    private String phoneNumber;
    @NotNull(message = "THE EMAIL IS REQUIRED")
    @Email(message = "Invalid email format")
    private String email;
    @NotNull(message = "THE PAYMENT ID IS REQUIRED")
    private Long paymentId;
}
