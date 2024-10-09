package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NaturalPersonDetailDTO {
    private Long naturalPersonId;
    private Long personId;
    private String identification;
    private Integer identificationTypeId;
    private String firstNames;
    private String lastNames;
    private String phoneNumber;
    private String cellphoneNumber;
    private String mainAddressLine;
    private String secondaryAddressLine;
    private String houseNumber;
    private LocationDTO addressLocation;
    private String sex;
    private String email;
}
