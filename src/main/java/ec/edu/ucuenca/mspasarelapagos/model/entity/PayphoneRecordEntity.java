package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.math.BigInteger;
import java.util.Map;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.type.SqlTypes;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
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

@Entity
@Table(name = "payphone_record")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Audited
public class PayphoneRecordEntity extends Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payphone_record")
    @Comment("Primary key for the payphone_record table")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_payment_order", nullable = false)
    @Comment("Foreign key reference to the bill_data table")
    private PaymentOrderEntity paymentOrder;

    @Column(name = "id_payphone")
    @Comment("Order id assigned by payphone")
    private BigInteger idPayphone;

    @Column(name = "client_tx_id")
    @Comment("UUID used to create payphone order")
    private String clientTxId;

    @Column(name = "payphone_res")
    @Comment("UUID used to create payphone order")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> payphoneRes;
}
