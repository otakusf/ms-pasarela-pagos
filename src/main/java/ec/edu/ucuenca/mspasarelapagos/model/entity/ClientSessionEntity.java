package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Class model object that represents the client session.
 *
 * @author jonnathan.valdez
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "client_session")
@NoArgsConstructor
@AllArgsConstructor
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

}
