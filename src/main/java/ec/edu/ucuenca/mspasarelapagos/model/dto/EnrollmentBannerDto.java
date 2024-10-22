package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class EnrollmentBannerDto {
    private String firstLastName;
    private String secondLastName;
    private String firstName;
    private String addressType;
    private String address;
    private String country;
    private LocalDateTime birthDate;
    private String gender;
    private String personalEmail;
    private String documentType;
    private String documentNumber;
    private String period;
    private String academicLevel;
    private String assignedProgramCode;
    private String billingDocumentType;
    private String billingDocumentNumber;
    private String billingRelationship;
    private String billingPhoneNumber;
    private String billingAddress;
    private String billingPersonalEmail;
    private String billPeriod;
    private String NRC;
    private String paymentDetailCode;
    private String payment;
    private String paymentSource;
    private String discount;
    private String discountPaymentSource;
}
