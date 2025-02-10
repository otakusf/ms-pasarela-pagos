package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
/**
 * Class dto object natural person
 * @author jonnathan.valdez
 * @version 1.0
 */
@Getter
@Setter
@NoArgsConstructor
public class NaturalPersonDetailDTO {
    /**
     * ID of the natural person
     */
    private Long naturalPersonId;
    /**
     * ID of the person
     */
    private Long personId;
    /**
     * Identification of person
     */
    private String identification;
    /**
     * Type ID of type identification
     */
    private Integer identificationTypeId;
    /**
     * First name of the person
     */
    private String firstName;
    /**
     * Second name of the person
     */
    private String secondName;
    /**
     * First Last name of the person
     */
    private String firstLastName;
    /**
     * Second Last name of the person
     */
    private String secondLastName;
    /**
     * Phone number of person
     */
    private String phoneNumber;
    /**
     * Cellphone number of person
     */
    private String cellphoneNumber;
    /**
     * Main address line
     */
    private String mainAddressLine;
    /**
     * Secondary address line
     */
    private String secondaryAddressLine;
    /**
     * House number
     */
    private String houseNumber;
    /**
     * Object location of the address
     */
    private LocationDTO addressLocation;
    /**
     * Sex of the person
     */
    private String sex;
    /**
     * Email address
     */
    private String email;
}
