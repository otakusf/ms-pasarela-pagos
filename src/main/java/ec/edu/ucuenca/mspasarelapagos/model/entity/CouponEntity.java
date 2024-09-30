package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

@Audited
@Getter
@Setter
@Entity
@Table(name = "coupon")
public class CouponEntity extends Auditoria implements Serializable {
    @Comment("Coupon ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_coupon")
    private Long idCoupon;

    @Comment("Code coupon unique")
    @NotNull
    @Column(unique = true, length = 50)
    private String code;

    @Comment("Type coupon")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_coupon_id", nullable = false)
    @NotNull
    private TypeCouponEntity typeCoupon;

    @Comment("Discount percentage of coupon")
    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    @Comment("Person limit of use coupon")
    @NotNull
    @Column(name = "person_limite")
    private Integer personLimit;

    @Comment("Description of coupon")
    @Column(length = 100)
    private String description;

    @Comment("Date from which the coupon is valid")
    @Column(name = "valid_from")
    @NotNull
    private LocalDateTime validFrom;

    @Comment("Date to which the coupon is valid")
    @Column(name = "valid_to")
    @NotNull
    private LocalDateTime validTo;

    @Comment("Status of coupon (true: active, false: inactive)")
    private Boolean status;

}