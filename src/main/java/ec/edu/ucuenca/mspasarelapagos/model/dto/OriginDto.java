package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OriginDto {

    private Long idOrigin;
    @NotNull(message = "THE APPLICATION ID IS REQUIRED")
    private String applicationId;
    @NotNull(message = "THE NAME APPLICATION IS REQUIRED")
    private String name;

}