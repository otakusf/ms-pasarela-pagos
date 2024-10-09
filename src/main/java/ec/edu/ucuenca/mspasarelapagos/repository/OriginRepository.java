package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OriginRepository extends JpaRepository<OriginEntity, Long> {

    OriginEntity findByIdOrigin(Long idOrigin);

}