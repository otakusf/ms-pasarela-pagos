package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;

import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonBackReference;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class model object origin entity
 * 
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "support_origin_email")
@NoArgsConstructor
@AllArgsConstructor
@Audited
@Builder
public class SupportEmailEntity extends Auditoria implements Serializable {
    /**
     * id origin
     */
    @Comment("Support email id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_support_email")
    private Long idSupportEmail;

    /**
     * name of the origin
     */
    @Comment("Support email address")
    @NotNull
    @Column(length = 50)
    private String email;

    @Comment("Support email recipient name")
    @NotNull
    @Column(length = 50)
    private String recipientName;

    @Comment("Support email recipient name")
    @NotNull
    @Column(length = 50)
    @Builder.Default
    private boolean allowUIDelete = true;

    @Comment("Related origin")
    @ManyToOne
    @JoinColumn(name = "id_origin")
    @JsonBackReference
    @NotNull
    private OriginEntity origin;

}
