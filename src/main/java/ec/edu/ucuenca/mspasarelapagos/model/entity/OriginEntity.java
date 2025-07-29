package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;
import java.util.List;

import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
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

    @Comment("Id that maps the origin back to GAS units")
    @Column(name = "unit_id")
    private Long unitId;

    @Comment("In theory this is the standard termCode we use for payments and it should change... at least I hope so")
    @Column(name = "term_code")
    private String termCode;

    @Comment("List of configured origins")
    @OneToMany(mappedBy = "origin", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<SubOriginEntity> subOrigins;

    @Comment("List of emails")
    @OneToMany(mappedBy = "origin", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<SupportEmailEntity> supportEmails;

}
