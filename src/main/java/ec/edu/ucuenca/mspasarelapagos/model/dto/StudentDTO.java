package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

@Getter
@Setter
@NoArgsConstructor
public class StudentDTO {
    private Long studentId;
    private NaturalPersonDTO naturalPerson;
    private Boolean current;
    private String bannerId; // Nullable
    private String institutionalEmail;
    private StudentTypeDTO studentType;
    private Long personSgaId;
}
