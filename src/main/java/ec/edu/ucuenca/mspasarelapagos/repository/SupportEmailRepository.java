package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.SupportEmailEntity;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SupportEmailRepository extends JpaRepository<SupportEmailEntity, Long> {
    // Add custom query methods if needed, e.g.:

    @Query("select se from SupportEmailEntity se where se.estaActivo = 'S' and se.origin.idOrigin = :originId ")
    List<SupportEmailEntity> findByOriginId(Long originId);

    @Query("select se from SupportEmailEntity se where se.estaActivo = 'S' and se.idSupportEmail= :supportEmailId")
    Optional<SupportEmailEntity> findById(Long supportEmailId);

}
