package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;

import org.hibernate.annotations.Comment;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.annotation.JsonBackReference;

import ec.edu.ucuenca.mspasarelapagos.model.interfaces.PaymentConfiguration;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
@Table(name = "payment_configuration")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Audited
public class PaymentConfigEntity extends Auditoria implements Serializable {
    /**
     * id payment
     */
    @Comment("Payment payment_configuration ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment_config")
    private Long idPaymentConfig;

    /**
     * Payment order associated with this payment
     */
    @Comment("Payment order associated with this payment")
    @ManyToOne
    @JoinColumn(name = "payment_id")
    @JsonBackReference
    private PaymentEntity payment;

    @Column(name = "config_type", nullable = false)
    private String configType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "config")
    private PaymentConfiguration config;

}
