package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class dto object origin
 * 
 * @author david.penafiel
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreateSubOriginDTO {

    @NotNull(message = "THE SUB ORIGIN NAME IS REQUIRED")
    private String name;

}
