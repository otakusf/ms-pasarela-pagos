package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Class repository of origin
 * @author mayra.llanos
 * @version 1.0
 */
public interface OriginRepository extends JpaRepository<OriginEntity, Long> {

    /**
     * Method for find origin by id origin
     * @param idOrigin
     * @return
     */
    OriginEntity findByIdOrigin(Long idOrigin);

}