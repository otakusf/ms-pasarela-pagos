package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerCampusCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerCountryCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerLvlCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerNationCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerPayDetailCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerProgramCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerSexCode;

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

    // Student information
    private String firstLastName;
    private String secondLastName;
    private String firstName;
    private String middleName;
    private String persMainStreet;
    private String persAddressCity;
    // private String persAddressCountry;
    private String persAddressNation;
    private String cellPhoneNumber;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private String birthdate;

    private String maritalStatusCode;
    private String sexCode;
    private String emailAddress;
    private String documentCode;
    private String documentNumber;
    private String tutorFirstLastName;
    private String tutorSecondLastName;
    private String tutorFirstName;
    private String tutorMiddleName;
    private String tutorDocumentCode;
    private String tutorDocumentNumber;
    private String tutorReltCode;
    private String billPhoneNumber;
    private String billMainStreet;
    private String billAddressCity;
    private String billAddressNation;
    private String billEmailAddress;
    private String admissionTypeCode;
    private String studentTypeCode;
    private String residenceCode;
    private String entryTermCode;
    private String levelCode;
    private String campusCode;
    private String program;
    private String crnCourse;
    private String payDetailCode;
    private String payAmount;
    private String payOrigin;
    private String payDiscountDetail;
    private String payDiscountAmount;
}
