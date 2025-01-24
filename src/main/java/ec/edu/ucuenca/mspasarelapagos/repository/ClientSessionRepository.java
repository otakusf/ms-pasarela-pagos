package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.ClientSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientSessionRepository extends JpaRepository<ClientSessionEntity, String> {
}
