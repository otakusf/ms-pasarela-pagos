package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Class model object origin entity
 * 
 * @author david.penafiel
 * @version 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateSubOriginEmailConfigDTO {

    @NotNull
    private Boolean includeOriginEmail;
}
