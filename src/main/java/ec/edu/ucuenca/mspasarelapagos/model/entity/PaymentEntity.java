package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Class model object payment entity
 * 
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */
@Audited
@Setter
@Getter
@Entity
@Table(name = "payment")
@Data
@NoArgsConstructor
@AllArgsConstructor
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
    @Comment("Id product related with payment")
    @Column(name = "product_id")
    @NotNull
    private String productId;

    /**
     * name by course related with payment
     */
    @Comment("Name product related with payment")
    @Column(name = "product_name")
    @NotNull
    private String productName;

    @Comment("Email to send updates about the payment")
    @Column(name = "notification_email")
    @NotNull
    private String notificationEmail;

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
     * plataform pay for payment
     */
    @Comment("Plataform Pay for payment")
    @ManyToOne
    @JoinColumn(name = "plataform_pay_id")
    private PlataformPayEntity plataformPay;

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
     * image id with proof of payment for transfers that are saved in alfresco
     */
    @Comment("Image ID with proof of payment for transfers that are saved in Alfresco")
    private String imageId;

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
    private PaymentOrderEntity paymentOrder;

}
