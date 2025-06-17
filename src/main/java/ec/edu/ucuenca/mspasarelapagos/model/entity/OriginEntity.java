package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.io.Serializable;
import java.util.List;

/**
 * Class model object origin entity
 * 
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "origin")
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class OriginEntity extends Auditoria implements Serializable {
    /**
     * id origin
     */
    @Comment("Origin Id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_origin")
    private Long idOrigin;

    /**
     * application id of the origin
     */
    @Comment("Application Id of the origin")
    @Column(name = "application_id", length = 50)
    @NotNull
    private String applicationId;

    /**
     * name of the origin
     */
    @Comment("Name of the application origin")
    @NotNull
    @Column(length = 50)
    private String name;

    /**
     * email of the origin
     */
    @Comment("Email that will be used to send notifications")
    @NotNull
    @Column(length = 50)
    private String email;

    /**
     * name of person in charge of the origin
     */
    @Comment("Name of the person in charge of the origin")
    @NotNull
    @Column(length = 50)
    private String personInCharge;

    // @Comment("List of emails")
    // @OneToMany(mappedBy = "origin", cascade = CascadeType.ALL, fetch =
    // FetchType.LAZY)
    // @JsonManagedReference
    // private List<SubOriginEntity> subOrigins;

}
