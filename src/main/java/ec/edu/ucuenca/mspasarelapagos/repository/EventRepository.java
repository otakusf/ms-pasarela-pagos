package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Class repository of origin
 * 
 * @author david.penafiel
 * @version 1.0
 */
public interface EventRepository extends JpaRepository<EventEntity, Long> {

}
