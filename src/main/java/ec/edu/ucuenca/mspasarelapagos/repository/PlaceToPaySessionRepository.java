package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PlaceToPaySessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlaceToPaySessionRepository extends JpaRepository<PlaceToPaySessionEntity, Long> {
    boolean existsByRequestIdAndReferenceCode(Long requestId, String referenceCode);
    Optional<PlaceToPaySessionEntity> findByRequestId(Long requestId);
}
