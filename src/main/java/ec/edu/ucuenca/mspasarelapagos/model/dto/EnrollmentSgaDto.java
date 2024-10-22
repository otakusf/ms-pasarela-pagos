package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class EnrollmentSgaDto {
    private String firstLastName;
    private String secondLastName;
    private String primaryStreet;
    private String secondaryStreet;
    private String email;
    //private Discounts[] discounts;
    private String billingEmail;
    private String billingAddress;
    private String billingIdentification;
    private String billingBusinessName;
    private String billingPhone;
    private String billingTaxpayerType;
    private String billingIdentificationType;
    private String billingPersonType;
    //private String enrollmentDate;
    //private String paymentDate;
    private String orderId;
    private String payphoneTransactionId;
    private String identification;
    //private String[] groupIds;
    private String firstName;
    private String secondName;
    private String buildingNumber;
    private String reference;
    private String mobilePhone;
    private String identificationType;
    private boolean useAlternateBillingData = true;
    private boolean validatedStudentData = true;
    private String amountToPay;
}
