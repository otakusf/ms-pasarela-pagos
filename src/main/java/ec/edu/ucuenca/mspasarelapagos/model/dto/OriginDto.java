package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class dto object origin
 * @author mayra.llanos
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OriginDto {

    /**
     * Id origin
     */
    private Long idOrigin;
    /**
     * id application origin
     */
    @NotNull(message = "THE APPLICATION ID IS REQUIRED")
    private String applicationId;
    /**
     * name application origin
     */
    @NotNull(message = "THE NAME APPLICATION IS REQUIRED")
    private String name;

}