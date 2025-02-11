package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

@Getter
@Setter
@NoArgsConstructor
public class NaturalPersonDTO {
    private PersonDTO person;
    private String names; // Mandatory
    private String firstName; // Mandatory
    private String secondName; // Mandatory
    private String firstLastName; // Mandatory
    private String secondLastName; // Mandatory
    private GenderDTO gender;
    private MaritalStatusDTO maritalStatus;
    private BloodTypeDTO bloodType;
    private EthnicityDTO ethnicity;
    private IndigenousNationalityDTO indigenousNationality;
    private SexDTO sex;
    private Boolean isDisabled;
    private Boolean isPatient;
    private Long naturalPersonId;
    private EmergencyContactDTO emergencyContact;
    private String photoId;

    // Getters and Setters
}
