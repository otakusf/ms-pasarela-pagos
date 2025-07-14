package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;

import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonBackReference;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonBackReference;

import java.io.Serializable;

/**
 * Class model object origin entity
 * 
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "sub_origin_email")
@NoArgsConstructor
@AllArgsConstructor
@Audited
@Builder
public class SubOriginEmailEntity extends Auditoria implements Serializable {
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

    @Comment("Related sub origin")
    @ManyToOne
    @JoinColumn(name = "id_sub_origin")
    @JsonBackReference
    private SubOriginEntity subOrigin;

}
