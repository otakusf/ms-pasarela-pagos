package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;
import java.util.List;

import org.hibernate.annotations.Comment;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.type.SqlTypes;

import ec.edu.ucuenca.mspasarelapagos.model.enums.ProductVirtualKeyTypeEnum;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class model object payment entity
 * 
 * @author david.penafiel
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "product_virtual_key")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Audited
public class ProductVirtualKeyEntity extends Auditoria implements Serializable {

    // For future maintainers:
    // I just want to say that, in my humble opinion, this is the stupidest and most
    // brilliant idea I've come up with so far during the development of this
    // project. This will either solve a lot of problems or blow up so hard that
    // I'll feel it in my next life. Good luck—let's be careful out there.

    /**
     * id payment
     */
    @Comment("Id used to relate other tables with a composite, variable product key from external services")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_product_key")
    private Long idProductKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "key_type", nullable = false)
    private ProductVirtualKeyTypeEnum keyType;

    @Column(name = "include_origin_email", nullable = false)
    private Boolean includeOriginEmail;

    @Column(name = "allow_broken_enrollment", nullable = false)
    @Builder.Default
    private Boolean allowBrokenEnrollment = false;

    @Comment("Where the products comes from")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_origin", nullable = false)
    @NotNull
    private OriginEntity origin;

    @Column(name = "key_body", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    // private Map<String, Object> keyBody;
    private ProductVirtualKeyBody keyBody;

    @OneToMany(mappedBy = "product")
    List<SubOriginEmailConfigEntity> subOriginConfigs;

}
