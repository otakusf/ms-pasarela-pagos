package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;

/**
 * Class dto object origin
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OriginDto {

    /**
     * Id origin
     */
    private Long idOrigin;
    private Long unitId;

    private String termCode;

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

    @NotNull(message = "THE NOTIFICATION EMAIL IS REQUIRED")
    @Email(message = "THE NOTIFICATION EMAIL IS INVALID")
    @NotEmpty(message = "THE NOTIFICATION EMAIL IS REQUIRED")
    private String email;

    @NotNull(message = "THE NAME PERSON RESPONSIBLE IS REQUIRED")
    @NotEmpty(message = "THE NAME PERSON RESPONSIBLE IS REQUIRED")
    private String personInCharge;

}
