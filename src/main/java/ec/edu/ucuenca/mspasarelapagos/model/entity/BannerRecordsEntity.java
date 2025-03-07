package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigInteger;
import java.time.LocalDate;

import org.hibernate.annotations.Comment;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;

@Entity
@Table(name = "banner_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BannerRecordsEntity extends Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_banner_records")
    @Comment("Primary key for the banner_records table")
    private BigInteger id;

    @ManyToOne
    @JoinColumn(name = "id_bill_data", nullable = false)
    @Comment("Foreign key reference to the bill_data table")
    private BillDataEntity billData;

    @Column(name = "banner_order_number")
    @Comment("Order number associated with the banner transaction")
    private BigInteger bannerOrderNumber;

    @Column(name = "bill_date")
    @Comment("Date when the bill was generated for the banner transaction")
    private LocalDate billDate;
}
