package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;

@Audited
@Getter
@Setter
@Entity
@Table(name = "payment_coupons")
public class PaymentCoupons {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment_coupons")
    private Integer idPaymentCoupons;

    @ManyToOne
    @JoinColumn(name = "payment_id", referencedColumnName = "id_payment")
    private PaymentEntity payment;

    @ManyToOne
    @JoinColumn(name = "coupon_id", referencedColumnName = "id_coupons")
    private CouponsEntity coupon;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;
}
