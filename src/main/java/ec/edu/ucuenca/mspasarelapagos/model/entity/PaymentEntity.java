package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import org.hibernate.annotations.Comment;
import org.hibernate.annotations.Where;
import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.FetchType;
import jakarta.persistence.CascadeType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class model object payment entity
 * 
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "payment")
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class PaymentEntity extends Auditoria implements Serializable {
    /**
     * id payment
     */
    @Comment("Payment ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment")
    private Long idPayment;

    /**
     * id person
     */
    @Comment("Person ID for payment")
    @Column(name = "person_id")
    @NotNull
    private Long idPerson;

    /**
     * public code of payment
     */
    @Comment("Public code for identifier payment")
    @Column(name = "public_code")
    private String publicCode;

    /**
     * identification of person
     */
    @Comment("Person identification for payment")
    @Column(name = "identification")
    @NotNull
    private String identification;

    /**
     * id course related with payment
     */
    // @Comment("Id product related with payment")
    // @Column(name = "product_id")
    // @NotNull
    // private String productId;

    /**
     * name by course related with payment
     */
    @Comment("Name product related with payment")
    @Column(name = "product_name")
    @NotNull
    private String productName;

    /**
     * payment status
     */
    @Comment("Payment status for payment")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus;

    /**
     * observation of status payment
     */
    @Comment("Observation of status payment")
    private String observation;

    /**
     * origin of payment
     */
    @Comment("Origin of the payment")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "origin_id")
    private OriginEntity origin;

    /**
     * original amount of payment
     */
    @Comment("Original amount of the payment without discounts")
    @Column(name = "original_amount", precision = 10, scale = 2)
    @NotNull
    private BigDecimal originalAmount;

    /**
     * total discount amount
     */
    @Comment("Total amount of all discounts applied")
    @Column(name = "total_discount_amount", precision = 10, scale = 2)
    private BigDecimal totalDiscountAmount;

    /**
     * total amount to be paid
     */
    @Comment("Total amount to be paid with the calculation of the respective discounts if any")
    @Column(name = "total_amount", precision = 10, scale = 2)
    @NotNull
    private BigDecimal totalAmount;

    /**
     * date vigent of payment
     */
    @Comment("Date until which the payment is valid")
    @NotNull
    private LocalDateTime vigent;

    /**
     * payment date
     */
    @Comment("Date that the payment was made")
    private LocalDateTime paymentDate;

    /**
     * Payment order associated with this payment
     */
    @Comment("Payment order associated with this payment")
    @ManyToOne
    @JoinColumn(name = "payment_order_id")
    @JsonBackReference
    private PaymentOrderEntity paymentOrder;

    // GIANT NOTE: This is a list just to keep consistent the database
    // relationships. In reality we should have only one config at a time
    // @Comment("List of configs")
    // @Where(clause = "esta_activo = 'S'")
    // @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL, fetch =
    // FetchType.LAZY)
    // @JsonManagedReference
    // private Set<PaymentConfigEntity> configs;

    @Comment("Course ID related with coupon")
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, foreignKey = @ForeignKey(name = "fk_virtual_key"))
    private ProductVirtualKeyEntity product;

    @Comment("List of payments coupon associated with this payment")
    @Where(clause = "esta_activo = 'S'")
    @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<PaymentCouponEntity> couponPayment;

}
