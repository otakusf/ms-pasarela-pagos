package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
/**
 * Class dto bill data dto by return the bill to be created.
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class BillDataDto {
    /**
     * Id of the bill data.
     */
    private Long idBillData;
    @NotNull(message = "THE IDENTIFICATION TYPE ID IS REQUIRED")
    /**
     * Id of the identification type.
     */
    private Long identificationTypeId;
    /**
     * Identifier document of the bill data.
     */
    @NotNull(message = "THE IDENTIFIER DOCUMENT IS REQUIRED")
    private String identifierDocument;
    /**
     * First name of the bill data.
     */
    @NotNull(message = "THE FIRST NAME IS REQUIRED")
    private String firstName;
    /**
     * Second name of the bill data.
     */
    private String secondName;
    /**
     * Last name of the bill data.
     */
    @NotNull(message = "THE LASTNAME IS REQUIRED")
    private String lastName;
    /**
     * Second last name of the bill data.
     */
    @NotNull(message = "THE ADDRESS IS REQUIRED")
    private String address;
    /**
     * Phone number of the bill data.
     */
    @NotNull(message = "THE PHONE NUMBER IS REQUIRED")
    private String phoneNumber;
    /**
     * Email of the bill data.
     */
    @NotNull(message = "THE EMAIL IS REQUIRED")
    private String email;
    /**
     * Payment entity of the bill data.
     */
    @NotNull(message = "THE PAYMENT ID IS REQUIRED")
    private PaymentEntity paymentEntity;
}
