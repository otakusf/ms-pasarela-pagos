package ec.edu.ucuenca.mspasarelapagos.model.entity;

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
import org.hibernate.envers.Audited;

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

/**
 * Represents a record for transactions originating from the payment gateway
 * (OpenERP).
 */
@Entity
@Table(name = "openerp_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Audited
public class OpenERPRecordsEntity extends Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_openerp_records")
    @Comment("Primary key for the openerp_records table.")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_bill_data", nullable = false)
    @Comment("Foreign key reference to the bill_data table.")
    private BillDataEntity billData;

    @Column(name = "bill_number")
    @Comment("Unique bill number associated with the transaction.")
    private BigInteger billNumber;

    @Column(name = "bill_date")
    @Comment("Date when the bill was generated for the transaction.")
    private LocalDate billDate;
}
