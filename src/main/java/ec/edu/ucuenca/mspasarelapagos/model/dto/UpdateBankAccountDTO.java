package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.enums.BankAccountType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
/**
 * Class dto object response alfresco
 * @author jonnathan.valdez
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class UpdateBankAccountDTO {
    /**
     * Bank account number
     */
    @Size(min = 10, max = 20, message = "Bank account number must be between 10 and 20 characters")
    private String bankAccountNumber;

    /**
     * Banking institution name of the bank account
     */
    @Size(max = 100, message = "Banking institution name can be up to 100 characters")
    private String bankingInstitutionName;

    /**
     * Identification of the account holder of the bank account
     */
    @Pattern(regexp = "\\d{10}|\\d{13}", message = "Identification must be either 10 or 13 digits")
    private String identification;

    /**
     * Email of the account holder of the bank account of the bank account
     */
    @Email(message = "Invalid email format")
    private String email;

    /**
     * Type of bank account of the bank account
     */
    private BankAccountType bankAccountType;

    /**
     * Account holder of the bank account of the bank account
     */
    @Size(max = 100, message = "Account holder can be up to 100 characters")
    private String accountHolder;
}
