package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.joda.time.DateTime;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Audited
@Getter
@Setter
@Entity
@Table(name = "coupons")
public class Coupons extends Auditoria implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_coupon")
    private Long id;

    @NotNull
    @Column(nullable = false, unique = true)
    private String code;

    @NotNull
    @Column(nullable = false, unique = true)
    private String type;

    @NotNull
    @Column(precision = 5, scale = 2)
    private BigDecimal discount_percentage;

    @NotNull
    @Column(nullable = false, unique = true)
    private int person_limit;

    @NotNull
    @Column(nullable = false, unique = true)
    private String description;

    @NotNull
    @Column(nullable = false, unique = true)
    private LocalDateTime valid_from;

    @NotNull
    @Column(nullable = false, unique = true)
    private DateTime valid_to;

    @NotNull
    @Column(nullable = false, unique = true)
    private boolean status;

}