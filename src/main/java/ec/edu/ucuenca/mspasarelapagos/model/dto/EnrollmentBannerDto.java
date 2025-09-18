package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * Class dto entollment for banner by return after created coupon
 * 
 * @author david.penafiel
 * @version 2.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnrollmentBannerDto {

    // Some values will be hard coded since in theory this will be used only for
    // "Educacion continua".... it should be fine
    // 06/09/2025 -> Only for EC my ass

    // GIANT NOTE
    // Unil this point we've encounter multiple issues, a particularly annoying
    // one is hitting the len limits of the ORACLE DB so always check the limits are
    // ok because the error "Verifique los datos personales" is not particularly
    // descriptive

    // Student information
    private String firstLastName; // Oracle DB len 60
    private String secondLastName; // Oracle DB len 60
    private String firstName; // Oracle DB len 60
    private String middleName; // Oracle DB len 60
    private String persMainStreet; // Oracle DB len 75
    private String persAddressCity; // Oracle DB len 75
    private String persAddressNation; // Oracle DB len 5
    private String cellPhoneCountry; // Oracle DB len 4
    private String cellPhoneNumber; // Oracle DB len 12

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private String birthdate; // Oracle DB transforms it later, just follow the patter

    private String maritalStatusCode; // Oracle DB len 1
    private String sexCode; // Oracle DB len 1
    private String emailAddress; // Oracle db len 128
    private String documentCode; // Oracle db len 4
    private String documentNumber; // Oracle db 50 -- quite large for a doc number --
    private String tutorFirstLastName; // Oracle db 60
    private String tutorSecondLastName; // Oracle db 60
    private String tutorFirstName; // Oracle db 60
    private String tutorMiddleName; // Oracle db 60
    private String tutorDocumentCode; // Oracle db 4
    private String tutorDocumentNumber; // Oracle db 50
    private String tutorReltCode;
    private String billPhoneCountry; // Oracle db len 4
    private String billPhoneNumber; // Oracle db len 12
    private String billMainStreet; // Oracle db len 75
    private String billAddressCity; // Oracle db len 50
    private String billAddressNation; // Oracle db len 5
    private String billEmailAddress; // Oracle db len 128
    private String admissionTypeCode; // Oracle db len 2
    private String studentTypeCode; // Oracle db len 1
    private String residenceCode; // Oracle db len 1
    private String entryTermCode; // Oracle db len 6
    private String levelCode; // Oracle db len 2
    private String campusCode; // Oracle db len 3
    private String program; // Oracle db len 12
    private String crnCourse; // Oracle db len 6
    private String payDetailCode; // Oracle db len 4
    private String payAmount;
    private String payOrigin; // Oracle db len 1
    private String payDiscountDetail; // Oracle db len 4
    private String payDiscountAmount;
}
