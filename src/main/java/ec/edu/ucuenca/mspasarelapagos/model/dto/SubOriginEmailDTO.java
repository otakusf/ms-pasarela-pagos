package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.*;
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
    /**
     * id origin
     */
    @Comment("Sub Origin Id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sub_origin_email")
    private Long idSubOriginEmail;

    /**
     * name of the origin
     */
    @Comment("Sub origin email")
    @NotNull
    @Column(length = 50)
    private String email;

    @Comment("Sub origin email recipient name")
    @NotNull
    @Column(length = 50)
    private String recipientName;

}
