package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Class dto object response alfresco
 * 
 * @author jhonnathan.valdez, mayra.llanos
 * @version 1.0
 */

@Getter
@Setter
@Entity
@Table(name = "coupon", indexes = {
        @Index(name = "idx_coupon_active_valid", columnList = "esta_activo, valid_from, valid_to")
})
@Audited
public class CouponEntity extends Auditoria implements Serializable {
    /**
     * id coupon
     */
    @Comment("Coupon ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_coupon")
    private Long idCoupon;

    /**
     * code unique
     */
    @Comment("Code coupon unique")
    @NotNull
    @Column(unique = true, length = 50)
    private String code;

    /**
     * type coupon
     */
    @Comment("Type coupon")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_coupon_id", nullable = false)
    @NotNull
    private TypeCouponEntity typeCoupon;

    @Comment("Origin the coupon is from")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_id")
    @NotNull
    private OriginEntity origin;

    /**
     * discount percentage
     */
    @Comment("Discount percentage of coupon")
    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    /**
     * description of coupon
     */
    @Comment("Description of coupon")
    @Column(length = 100)
    private String description;

    /**
     * date valid from coupon
     */
    @Comment("Date from which the coupon is valid")
    @Column(name = "valid_from")
    @NotNull
    private LocalDateTime validFrom;

    /**
     * date valid to coupon
     */
    @Comment("Date to which the coupon is valid")
    @Column(name = "valid_to")
    @NotNull
    private LocalDateTime validTo;

    /**
     * status coupon
     */
    @Comment("Status of coupon (true: active, false: inactive)")
    private Boolean status;

    /**
     * id faculty to apply the coupon
     */
    @Comment("Id Faculty to apply the coupon")
    @Column(name = "faculty_id")
    private Long idFaculty;
}
