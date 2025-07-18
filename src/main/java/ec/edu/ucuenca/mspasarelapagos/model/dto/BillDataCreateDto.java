package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class dto bill data create dto by receive the data of the bill to be created.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BillDataCreateDto {
    /**
     * Id of the bill data.
     */
    private Long idBillData;
    /**
     * Id of the identification type.
     */
    @NotNull(message = "THE IDENTIFICATION TYPE ID IS REQUIRED")
    private Long identificationTypeId;
    /**
     * Identifier document of the bill data.
     */
    @NotNull(message = "THE IDENTIFIER DOCUMENT IS REQUIRED")
    @Pattern(regexp = "^[a-zA-Z0-9]{8,15}$", message = "Identification must be between 8 and 15 alphanumeric characters")
    private String identifierDocument;
    /**
     * First name of the bill data.
     */
    @NotNull(message = "THE FIRST NAME IS REQUIRED")
    @NotEmpty
    private String firstName;
    /**
     * Second name of the bill data.
     */
    private String secondName;
    /**
     * Last name of the bill data.
     */
    @NotNull(message = "THE LAST NAME IS REQUIRED")
    @NotEmpty
    private String lastName;
    /**
     * Second last name of the bill data.
     */
    @NotNull(message = "THE ADDRESS IS REQUIRED")
    @NotEmpty
    @Size(min = 1, max = 70)
    private String address;
    /**
     * Phone number of the bill data.
     */
    @NotNull(message = "THE PHONE NUMBER IS REQUIRED")
    @NotEmpty
    private String phoneNumber;
    /**
     * Email of the bill data.
     */
    @NotNull(message = "THE EMAIL IS REQUIRED")
    @Email(message = "Invalid email format")
    private String email;
    /**
     * Id of the payment.
     */
    @NotNull(message = "THE PAYMENT ID IS REQUIRED")
    private Long paymentOrderId;
}
