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
    private String personId;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "id_payment_status")
    private PaymentStatusEntity PaymentStatus;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "id_plataform_pay")
    private PlataformPayEntity PlataformPay;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "id_origin")
    private OriginEntity origin;

    @Column(precision = 10, scale = 2)
    private BigDecimal originalAmount;

    @Column(name = "total_discount_amount", precision = 10, scale = 2)
    private BigDecimal totalDiscountAmount;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    private LocalDateTime vigent;

}
