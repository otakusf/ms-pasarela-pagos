package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.Where;
import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonBackReference;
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
@Table(name = "sub_origin")
@NoArgsConstructor
@AllArgsConstructor
@Audited
@Builder
public class SubOriginEntity extends Auditoria implements Serializable {
    /**
     * id origin
     */
    @Comment("Sub Origin Id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sub_origin")
    private Long idSubOrigin;

    /**
     * name of the origin
     */
    @Comment("Sub origin name")
    @NotNull
    @Column(length = 50)
    private String name;

    @Comment("Related sub origin")
    @ManyToOne
    @JoinColumn(name = "origin_id")
    @JsonBackReference
    private OriginEntity origin;

    @Comment("List of emails")
    @OneToMany(mappedBy = "subOrigin", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    @Where(clause = "esta_activo= 'S' ")
    private List<SubOriginEmailEntity> emails;

    @OneToMany(mappedBy = "subOrigin")
    @Where(clause = "esta_activo= 'S' ")
    @JsonManagedReference
    List<SubOriginEmailConfigEntity> subOriginConfigs;

}
