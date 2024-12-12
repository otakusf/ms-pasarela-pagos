package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

@Getter
@Setter
@NoArgsConstructor
public class PersonIdentificationDTO {
    private boolean isMain;
    private int identificationTypeId;
    private String identification;
    private String description; // Nullable
    private String code;

    // Getters and Setters
}
