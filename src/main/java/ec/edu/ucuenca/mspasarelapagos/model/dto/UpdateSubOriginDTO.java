package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * Class model object origin entity
 *
 * @author david.penafiel
 * @version 1.0
 */

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateSubOriginDTO {

    @NotNull
    @NotEmpty
    private String name;
}
