package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;

import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class model object for full student discount configuration entity
 * 
 * @author david.penafiel
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "automatic_discount_config")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Audited
public class AutomaticDiscountConfigEntity extends Auditoria implements Serializable {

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
    @JoinColumn(name = "id_product_virtual_key", nullable = false)
    @NotNull
    private ProductVirtualKeyEntity productVirtualKey;

    @Comment("Coupon that apply a certain discount")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_coupon", nullable = false)
    @NotNull
    private CouponEntity coupon;

}
