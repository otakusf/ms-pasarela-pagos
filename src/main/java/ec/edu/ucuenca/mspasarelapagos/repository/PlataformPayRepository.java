package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Class repository of plataform pay
 * @author mayra.llanos
 * @version 1.0
 */
public interface PlataformPayRepository extends JpaRepository<PlataformPayEntity,Long> {

    /**
     * Method that find plataform pay by idPlataformPay
     * @param idPlataformPay
     * @return
     */
    PlataformPayEntity findByIdPlataformPay(Long idPlataformPay);

}