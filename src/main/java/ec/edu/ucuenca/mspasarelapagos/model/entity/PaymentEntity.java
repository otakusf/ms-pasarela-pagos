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
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Audited
@Setter
@Getter
@Entity
@Table(name = "payment")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEntity extends Auditoria implements Serializable{
    @Comment("Payment ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment")
    private Long idPayment;

    @Comment("Person ID for payment")
    @Column(name = "person_id")
    @NotNull
    private Long idPerson;

    @Comment("Public code for identifier payment")
    @Column(name = "public_code")
    @NotNull
    private String publicCode;

    @Comment("Person identification for payment")
    @Column(name = "identification")
    @NotNull
    private String identification;

    @Comment("Payment status for payment")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "payment_status_id")
    private PaymentStatusEntity PaymentStatus;

    @Comment("Plataform Pay for payment")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "plataform_pay_id")
    private PlataformPayEntity PlataformPay;

    @Comment("Origin of the payment")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "origin_id")
    private OriginEntity origin;

    @Comment("Id course relation with payment")
    @Column(name = "course_id")
    @NotNull
    private Long courseId;

    @Comment("Original amount of the payment without discounts")
    @Column(name = "original_amount",precision = 10, scale = 2)
    @NotNull
    private BigDecimal originalAmount;

    @Comment("Total amount of all discounts applied")
    @Column(name = "total_discount_amount", precision = 10, scale = 2)
    private BigDecimal totalDiscountAmount;

    @Comment("Total amount to be paid with the calculation of the respective discounts if any")
    @Column(name = "total_amount", precision = 10, scale = 2)
    @NotNull
    private BigDecimal totalAmount;

    @Comment("Date until which the payment is valid")
    @NotNull
    private LocalDateTime vigent;

    @Comment("Image ID with proof of payment for transfers that are saved in Alfresco")
    private String imageId;

}
