package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailEntity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SubOriginEmailRepository extends JpaRepository<SubOriginEmailEntity, Long> {
    // Example: List<SubOriginEmailEntity> findBySubOriginIdSubOrigin(Long
    // subOriginId);

    @Query("select e from SubOriginEmailEntity e where e.estaActivo = 'S' and e.subOrigin.idSubOrigin = :subOriginId")
    List<SubOriginEmailEntity> findBySubOriginId(Long subOriginId);

    @Query("select e from SubOriginEmailEntity e where e.estaActivo = 'S' and e.subOrigin.idSubOrigin = :subOriginId and e.idSubOriginEmail = :emailId")
    SubOriginEmailEntity findBySubOriginIdAndEmailId(Long subOriginId, long emailId);

    @Query("select e from SubOriginEmailEntity e where e.estaActivo = 'S' and e.subOrigin.idSubOrigin = :subOriginId and e.idSubOriginEmail IN :emailIds")
    List<SubOriginEmailEntity> findAllBySubOriginIdAndEmailId(Long subOriginId, Set<Long> emailIds);

}
