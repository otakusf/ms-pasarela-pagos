package ec.edu.ucuenca.mspasarelapagos.model.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.util.Map;

/**
 * Class model object payment entity
 * 
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "payment_details")
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDetailsEntity extends Auditoria implements Serializable {
    /**
     * id payment
     */
    @Comment("Payment detials ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment_details")
    private Long idPaymentDetails;

    /**
     * Payment order associated with this payment
     */
    @Comment("Payment order associated with this payment")
    @ManyToOne
    @JoinColumn(name = "payment_id")
    @JsonBackReference
    private PaymentEntity payment;

    @Column(name = "detail_type", nullable = false)
    private String detailType;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> details;

}
