package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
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
public class SubOriginEmailDTO {

    private Long idSubOriginEmail;

    @NotNull
    @NotEmpty
    @Email
    private String email;

    @NotNull
    @NotEmpty
    private String recipientName;

}
