package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment")
    private Integer idPayment;

    @Column(name = "person_id")
    private String idPerson;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "payment_status_id")
    private PaymentStatusEntity PaymentStatus;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "plataform_pay_id")
    private PlataformPayEntity PlataformPay;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "origin_id")
    private OriginEntity origin;

    @Column(name = "original_amount",precision = 10, scale = 2)
    private BigDecimal originalAmount;

    @Column(name = "total_discount_amount", precision = 10, scale = 2)
    private BigDecimal totalDiscountAmount;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    private LocalDateTime vigent;

}
