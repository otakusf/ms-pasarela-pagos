package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailConfigEntity;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SubOriginEmailConfigRepository extends JpaRepository<SubOriginEmailConfigEntity, Long> {
    // You can add custom queries if needed, for example:
    // List<SubOriginEmailConfigEntity> findBySubOriginIdSubOrigin(Long
    // subOriginId);
    // List<SubOriginEmailConfigEntity> findByProductId(Long productId);
    //

    @Query("select ec from SubOriginEmailConfigEntity ec where ec.estaActivo = 'S' and ec.subOrigin.idSubOrigin = :subOriginId")
    List<SubOriginEmailConfigEntity> findBySubOriginId(Long subOriginId);

    @Query("select ec from SubOriginEmailConfigEntity ec where ec.estaActivo = 'S' and ec.subOrigin.idSubOrigin = :subOriginId and ec.idEmailConfig = :configId")
    SubOriginEmailConfigEntity findBySubOriginIdAndConfigId(Long subOriginId, Long configId);

    @Query("select ec from SubOriginEmailConfigEntity ec where ec.estaActivo = 'S' and ec.product.idProductKey= :virtualKeyId")
    List<SubOriginEmailConfigEntity> findByVirtualKeyId(Long virtualKeyId);

    @Query("select ec from SubOriginEmailConfigEntity ec where ec.estaActivo = 'S' and ec.subOrigin.idSubOrigin = :subOriginId and ec.idEmailConfig IN :configIds")
    List<SubOriginEmailConfigEntity> findAllBySubOriginIdAndConfigId(Long subOriginId, Set<Long> configIds);

}
