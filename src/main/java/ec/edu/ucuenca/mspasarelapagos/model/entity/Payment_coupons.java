package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Audited
@Getter
@Setter
@Entity
@Table(name = "payment_coupons")
public class Payment_coupons {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment_coupons")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_payment", nullable = false)
    private Payment payment_id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_payment", nullable = false)
    private Coupons coupons_id;

    @NotNull
    @Column(precision = 10, scale = 2)
    private LocalDateTime courseId;
}
