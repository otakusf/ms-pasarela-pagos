package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Class model object payment coupon entity
 * @author mayra.llanos
 * @version 1.0
 */
@Audited
@Getter
@Setter
@Entity
@Table(name = "payment_coupon",  uniqueConstraints = {
        @UniqueConstraint(columnNames = {"payment_id", "coupon_id"})
})
public class PaymentCouponEntity extends Auditoria implements Serializable {
    /**
     * id payment coupon
     */
    @Comment("Payment Coupon ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment_coupon")
    private Long idPaymentCoupon;

    /**
     * Payment entity of relation with coupon
     */
    @Comment("Payment with relation the coupon")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "payment_id", referencedColumnName = "id_payment")
    private PaymentEntity payment;

    /**
     * Coupon entity of relation with payment
     */
    @Comment("Coupon with relation the payment")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "coupon_id", referencedColumnName = "id_coupon")
    private CouponEntity coupon;

    /**
     * Discount amount of the total payment value according to the percentage of the related coupon
     */
    @Comment("Discount amount of the total payment value according to the percentage of the related coupon")
    @Column(name = "discount_amount", precision = 10, scale = 2)
    @NotNull
    private BigDecimal discountAmount;
}
