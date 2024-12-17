package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.enums.BankAccountType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Class dto create bank account to new created coupon
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class CreateBankAccountDTO {

    private Long idBankAccount;

    /**
     * Bank account number
     */
    @NotBlank(message = "Bank account number is mandatory")
    @Size(min = 10, max = 20, message = "Bank account number must be between 10 and 20 characters")
    private String bankAccountNumber;

    /**
     * Banking institution name to new account
     */
    @NotBlank(message = "Banking institution name is mandatory")
    @Size(max = 100, message = "Banking institution name can be up to 100 characters")
    private String bankingInstitutionName;

    /**
     * identification related by new account
     */
    @NotBlank(message = "Identification is mandatory")
    @Pattern(regexp = "\\d{10}|\\d{13}", message = "Identification must be either 10 or 13 digits")
    private String identification;

    /**
     * email related by new account
     */
    @NotBlank(message = "Email is mandatory")
    @Email(message = "Invalid email format")
    private String email;

    /**
     * bank account type related by new account
     */
    @NotNull(message = "Bank account type is mandatory")
    private BankAccountType bankAccountType;

    /**
     * account holder related by new account
     */
    @NotBlank(message = "Account holder is mandatory")
    @Size(max = 100, message = "Account holder can be up to 100 characters")
    private String accountHolder;
}
