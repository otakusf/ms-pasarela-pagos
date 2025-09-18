package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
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
@Table(name = "event_breaker")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class EventBreakerEntity extends Auditoria implements Serializable {

    // README: This implementation relies on a partial unique index to enforce
    // uniqueness for event breakers. We didn't have
    // a migration tool like Flyway or Liquibase in place, so the index is created
    // manually.
    //
    // CREATE UNIQUE INDEX uq_failure_summary_active_general
    // ON public.event_breaker(id_product_key, event_type)
    // WHERE cleared = false AND esta_activo = 'S';
    //
    // This partial index ensures that only one (id_product_key, event_type) pair
    // exists in the "active and not cleared" state at any given time.
    // Combined with an INSERT ... ON CONFLICT query, this allows inserts and
    // updates to support concurrency while keeping the data consistent.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_event_breaker")
    private Long idEventBreaker;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private GatewayEventType eventType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_key", referencedColumnName = "id_product_key")
    private ProductVirtualKeyEntity virtualKey;

    @Column(name = "current_count", nullable = false)
    private int currentCount;

    @Column(name = "last_event_at", nullable = false)
    private LocalDateTime lastEventAt;

    @Column(name = "cleared", nullable = false)
    private Boolean cleared;

    @Column(name = "notified", nullable = false)
    private Boolean notified;
}
