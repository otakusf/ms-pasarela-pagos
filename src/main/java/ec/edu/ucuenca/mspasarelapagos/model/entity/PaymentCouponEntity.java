package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;

@Audited
@Getter
@Setter
@Entity
@Table(name = "payment_coupon")
public class PaymentCouponEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment_coupon")
    private Integer idPaymentCoupon;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "payment_id", referencedColumnName = "id_payment")
    private PaymentEntity payment;


    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;
}
