package ec.edu.ucuenca.mspasarelapagos.model.entity;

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
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
    private Payment payment;

    // Si necesitas acceder directamente al ID del pago, puedes mantener este campo
    // pero márquelo como insertable=false, updatable=false
    @Column(name = "payment_id", insertable = false, updatable = false)
    private Integer paymentId;

    @ManyToOne
    @JoinColumn(name = "coupon_id", referencedColumnName = "id_coupons")
    private Coupons coupon;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;
}
