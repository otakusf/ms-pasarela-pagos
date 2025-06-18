package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SubOriginRepository extends JpaRepository<SubOriginEntity, Long> {
    // Add custom query methods if needed, e.g.:

    @Query("select so from SubOriginEntity so where so.estaActivo = 'S' and so.origin.idOrigin = :originId ")
    List<SubOriginEntity> findByOriginId(Long originId);

    @Query("select so from SubOriginEntity so where so.estaActivo = 'S' and so.idSubOrigin = :subOriginId and so.origin.idOrigin = :originId ")
    SubOriginEntity findBySubOriginIdAndOriginId(Long subOriginId, Long originId);
}
