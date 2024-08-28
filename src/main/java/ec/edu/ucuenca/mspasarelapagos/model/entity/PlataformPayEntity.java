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
@Table(name = "plataform_pay")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlataformPayEntity extends Auditoria implements Serializable {
    @Comment("Plataform Pay ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plataform_pay")
    private Integer idPlataformPay;

    @Comment("Name of the plataform pay")
    @NotNull
    @Column(length = 50)
    private String name;

    @Comment("Description of the plataform pay")
    @Column(length = 50)
    private String description;
}
