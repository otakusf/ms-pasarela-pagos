package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Map;

import org.hibernate.annotations.Comment;
import org.hibernate.annotations.JdbcTypeCode;

import ec.edu.ucuenca.mspasarelapagos.model.dto.EnrollmentBannerDto;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import org.hibernate.type.SqlTypes;
import org.springframework.http.HttpStatus;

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
