package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;

import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class model object plataform pay
 * 
 * @author mayra.llanos
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "plataform_pay")
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class PlataformPayEntity extends Auditoria implements Serializable {
    /**
     * id plataform pay
     */
    @Comment("Plataform Pay ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plataform_pay")
    private Long idPlataformPay;

    /**
     * name plataform pay
     */
    @Comment("Name of the plataform pay")
    @NotNull
    @Column(length = 50)
    private String name;

    /**
     * description plataform pay
     */
    @Comment("Description of the plataform pay")
    @Column(length = 50)
    private String description;
}
