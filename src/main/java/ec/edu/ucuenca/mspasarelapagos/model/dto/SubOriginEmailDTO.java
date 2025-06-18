package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * Class model object origin entity
 * 
 * @author jonnathan.valdez, mayra.llanos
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
