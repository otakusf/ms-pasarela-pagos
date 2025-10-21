package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.math.BigInteger;
import java.time.LocalDate;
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

import ec.edu.ucuenca.mspasarelapagos.model.dto.EnrollmentBannerDto;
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
@Table(name = "banner_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Audited
public class BannerRecordsEntity extends Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_banner_records")
    @Comment("Primary key for the banner_records table")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_bill_data", nullable = false)
    @Comment("Foreign key reference to the bill_data table")
    private BillDataEntity billData;

    @Column(name = "enrollment_request")
    @Comment("Request body")
    @JdbcTypeCode(SqlTypes.JSON)
    private EnrollmentBannerDto enrollmentBannerDto;

    @Column(name = "enrollment_response")
    @Comment("Request response")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> enrollmentResponse;

    @Column(name = "requestStatus")
    @Comment("Request http status")
    private int requestStatus;

    @Column(name = "banner_order_number")
    @Comment("Order number associated with the banner transaction")
    private BigInteger bannerOrderNumber;

    @Column(name = "bill_date")
    @Comment("Date when the bill was generated for the banner transaction")
    private LocalDate billDate;
}
