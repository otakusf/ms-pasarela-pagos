package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;

@Getter
@Setter
@Entity
@Table(name = "placetopay_sessions")
@NoArgsConstructor
@AllArgsConstructor
public class PlaceToPaySessionEntity {
    @Comment("PlaceToPay Session Id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_place_to_pay_session")
    private Long id;

    @Comment("PlaceToPay Request Id")
    @Column(name = "request_id", unique = true)
    private Long requestId;

    @Comment("PlaceToPay Reference Code")
    @Column(name = "reference_code", unique = true)
    private String referenceCode;
}
