package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.boot.jaxb.Origin;

import java.io.Serializable;

/**
 * Class model object for full student discount configuration entity
 * 
 * @author david.penafiel
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "full_student_discount_config")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FullStudentDiscountConfigEntity extends Auditoria implements Serializable {

    /**
     * id payment
     */
    @Comment("Id used to relate other tables with a composite, variable product key from external services")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_config")
    private Long idConfig;

    @Comment("Product virtual key")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_key", nullable = false)
    @NotNull
    private ProductKeyEntity productKey;

    @Comment("Coupon that apply a certain discount")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_coupon", nullable = false)
    @NotNull
    private CouponEntity coupon;

    @Comment("Where the products comes from")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_origin", nullable = false)
    @NotNull
    private OriginEntity origin;

}
