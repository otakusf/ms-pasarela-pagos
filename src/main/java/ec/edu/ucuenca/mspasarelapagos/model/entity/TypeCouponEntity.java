package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import java.io.Serializable;

/**
 * Class model object type coupon entity
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@Entity
@Table(name = "type_coupon")
@Audited
public class TypeCouponEntity extends Auditoria implements Serializable {
    /**
     * id type coupon
     */
    @Comment("Type Coupon ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_coupon")
    private Long idTypeCoupon;

    /**
     * description of type coupon
     */
    @Comment("description of type coupon")
    @NotNull
    @Column(unique = true, length = 50)
    private String description;
}
