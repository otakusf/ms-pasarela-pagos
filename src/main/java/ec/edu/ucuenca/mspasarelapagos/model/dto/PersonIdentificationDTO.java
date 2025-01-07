package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.NoArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;

@Getter
@Setter
@NoArgsConstructor
public class PersonIdentificationDTO {
    @JsonProperty
    private boolean isMain;
    private int identificationTypeId;
    private String identification;
    private String description; // Nullable
    private String code;

    // Getters and Setters
}
