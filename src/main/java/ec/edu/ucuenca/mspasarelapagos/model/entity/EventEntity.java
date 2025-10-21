package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;

@Entity
@Table(name = "event")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class EventEntity extends Auditoria implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_incident")
    private Long idIncident;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private GatewayEventType eventType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_payment", referencedColumnName = "id_payment")
    private PaymentEntity payment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_key", referencedColumnName = "id_product_key")
    private ProductVirtualKeyEntity virtualKey;

    @Column(name = "cleared", nullable = false)
    private Boolean cleared;
}
