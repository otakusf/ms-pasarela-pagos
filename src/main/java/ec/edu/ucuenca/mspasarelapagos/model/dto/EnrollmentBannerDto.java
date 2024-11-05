package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
/**
 * Class dto entollment for banner by return after created coupon
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class EnrollmentBannerDto {
    /**
     * First name of the new student for enrollment
     */
    private String firstName;
    /**
     * Type of address
     */
    private String addressType;
    /**
     * Address of the new student
     */
    private String address;
    /**
     * Country of the new student
     */
    private String country;
    /**
     * Birth date of the new student
     */
    private LocalDateTime birthDate;
    /**
     * Gender of the new student
     */
    private String gender;
    /**
     * Personal email of the new student
     */
    private String personalEmail;
    /**
     * Type of document
     */
    private String documentType;
    /**
     * Document number
     */
    private String documentNumber;
    /**
     * Enrollment period
     */
    private String period;
    /**
     * Academic level of the new student
     */
    private String academicLevel;
    /**
     * Assigned program code
     */
    private String assignedProgramCode;
    /**
     * Type of billing document
     */
    private String billingDocumentType;
    /**
     * Billing document number
     */
    private String billingDocumentNumber;
    /**
     * Billing relationship
     */
    private String billingRelationship;
    /**
     * Billing phone number
     */
    private String billingPhoneNumber;
    /**
     * Billing address
     */
    private String billingAddress;
    /**
     * Billing personal email
     */
    private String billingPersonalEmail;
    /**
     * Billing period
     */
    private String billPeriod;
    /**
     * NRC code identify course in banner
     */
    private String NRC;
    /**
     * Payment detail code
     */
    private String paymentDetailCode;
    /**
     * Payment amount
     */
    private String payment;
    /**
     * Source of payment
     */
    private String paymentSource;
    /**
     * Discount amount
     */
    private String discount;
    /**
     * Source of discount payment
     */
    private String discountPaymentSource;

}
