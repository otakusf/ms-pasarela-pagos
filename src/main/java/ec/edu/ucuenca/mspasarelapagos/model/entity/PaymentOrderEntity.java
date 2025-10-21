package ec.edu.ucuenca.mspasarelapagos.model.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.CascadeType;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Setter;
import lombok.Getter;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.Comment;
// import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class model object payment order entity
 *
 * @author jonnathan.valdez
 * @version 1.0
 */
@EqualsAndHashCode(callSuper = true)

@Setter
@Getter
@Entity
@Table(name = "payment_order")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class PaymentOrderEntity extends Auditoria implements Serializable {

    /**
     * Payment Order ID
     */
    @Comment("Payment Order ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment_order")
    private Long idPaymentOrder;

    /**
     * Public code for the payment order
     */
    @Comment("Public code for identifier payment order")
    @Column(name = "public_code", unique = true)
    @NotNull
    private String publicCode;

    /**
     * Identification of the person related to the payment order
     */
    @Comment("Person identification related to the payment order")
    @Column(name = "identification")
    @NotNull
    private String identification;

    /**
     * Total amount of the payment order
     */
    @Comment("Total amount of the payment order")
    @Column(name = "total_amount", precision = 10, scale = 2)
    @NotNull
    private BigDecimal totalAmount;

    /**
     * Status of the payment order
     */
    @Comment("Status of the payment order")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_order_status")
    private PaymentOrderStatus paymentOrderStatus;

    /**
     * Date until which the payment order is valid
     */
    @Comment("Date until which the payment order is valid")
    @NotNull
    private LocalDateTime validUntil;

    /**
     * List of payments associated with this payment order
     */
    @Comment("List of payments associated with this payment order")
    @OneToMany(mappedBy = "paymentOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<PaymentEntity> payments;

    /**
     * Observation for the payment order
     */
    @Comment("Observation for the payment order")
    private String observation;

    /**
     * Date that the order payment was completed
     */
    @Comment("Date that the order payment was completed")
    private LocalDateTime dateCompleted;

    @OneToOne(mappedBy = "paymentOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false)
    @Comment("Bill data associated with this payment order")
    private BillDataEntity billData;

    @Comment("Email to send updates about the payment")
    @Column(name = "notification_email")
    @NotNull
    private String notificationEmail;

    /**
     * plataform pay for payment
     */
    @Comment("Plataform Pay for payment")
    @ManyToOne
    @JoinColumn(name = "plataform_pay_id")
    private PlataformPayEntity plataformPay;

}
