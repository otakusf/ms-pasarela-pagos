package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.envers.Audited;

/**
 * Class model object that represents the client session.
 *
 * @author jonnathan.valdez
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "client_session", indexes = {
        @Index(name = "idx_id_client_session", columnList = "id_client_session")
})
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class ClientSessionEntity {
    /**
     * id client session
     */
    @Id
    @Column(name = "id_client_session", updatable = false, nullable = false, unique = true)
    private String idClientSession;

    /**
     * list of id that payments are pending
     */
    @Column(name = "pending_id_payment")
    private List<String> pendingIdPayments;

    @Column(name = "create_date", updatable = false, nullable = false)
    private LocalDateTime createDate = LocalDateTime.now();
}
