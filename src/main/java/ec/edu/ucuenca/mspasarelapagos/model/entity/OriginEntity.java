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

import java.io.Serializable;

@Audited
@Setter
@Getter
@Entity
@Table(name = "origin")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OriginEntity extends Auditoria implements Serializable {
    @Comment("Origin Id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_origin")
    private Integer idOrigin;

    @Comment("Application Id of the origin")
    @Column(name = "application_id", length = 50)
    @NotNull
    private String applicationId;

    @Comment("Name of the application origin")
    @NotNull
    @Column(length = 50)
    private String name;
}