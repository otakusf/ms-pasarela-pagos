package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Class repository of origin
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface OriginRepository extends JpaRepository<OriginEntity, Long> {

    /**
     * Method for find origin by id origin
     * 
     * @param idOrigin
     * @return
     */
    @Query("FROM OriginEntity o WHERE o.estaActivo = 'S' and o.idOrigin = :idOrigin")
    OriginEntity findByIdOrigin(Long idOrigin);

    @Query("FROM OriginEntity o WHERE o.estaActivo = 'S' and o.unitId = :unitId")
    OriginEntity findByUnitId(Long unitId);

    @Query("FROM OriginEntity o WHERE o.estaActivo = 'S' and o.termCode = :termCode")
    OriginEntity findByTermCode(String termCode);

    @Query("FROM OriginEntity o WHERE o.estaActivo = 'S' and o.idOrigin in :idOrigin")
    List<OriginEntity> findAllByIdOrigin(List<Long> idOrigin);

}
