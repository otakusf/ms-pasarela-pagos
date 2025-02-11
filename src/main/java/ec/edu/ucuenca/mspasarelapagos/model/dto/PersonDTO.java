package ec.edu.ucuenca.mspasarelapagos.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.util.List;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

@Getter
@Setter
@NoArgsConstructor
public class PersonDTO {
    private Integer personId; // Nullable
    private List<PersonIdentificationDTO> personIdentifications;
    private String email;
    private String phoneNumber; // Nullable
    private String cellphoneNumber; // Nullable
                                    //
    @JsonFormat(pattern = "yyyy-MM-dd") // Matches the format in your JSON
    private LocalDate birthDate;
    private LocationDTO birthPlace;
    private String mainAddressLine;
    private String secondaryAddressLine; // Nullable
    private String houseNumber; // Nullable
    private LocationDTO addressLocation;

    // Getters and Setters
}
