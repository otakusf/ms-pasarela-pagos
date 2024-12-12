package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

@Getter
@Setter
@NoArgsConstructor
public class EmergencyContactDTO {
    private int emergencyContactId;
    private String cellphoneNumber;
    private String names;
    private String address;
    private String email; // Nullable
    private String relationship;
    private NaturalPersonDTO naturalPerson; // Circular reference

    // Getters and Setters
}
