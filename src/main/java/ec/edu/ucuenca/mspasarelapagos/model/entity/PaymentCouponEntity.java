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

@Audited
@Getter
@Setter
@Entity
@Table(name = "payment_coupon",  uniqueConstraints = {
        @UniqueConstraint(columnNames = {"payment_id", "coupon_id"})
})
public class PaymentCouponEntity extends Auditoria implements Serializable {
    @Comment("Payment Coupon ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment_coupon")
    private Long idPaymentCoupon;

    @Comment("Payment with relation the coupon")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "payment_id", referencedColumnName = "id_payment")
    private PaymentEntity payment;

    @Comment("Coupon with relation the payment")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "coupon_id", referencedColumnName = "id_coupon")
    private CouponEntity coupon;

    @Comment("Discount amount of the total payment value according to the percentage of the related coupon")
    @Column(name = "discount_amount", precision = 10, scale = 2)
    @NotNull
    private BigDecimal discountAmount;
}
