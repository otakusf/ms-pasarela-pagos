package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlataformPayRepository extends JpaRepository<PlataformPayEntity,Long> {

    PlataformPayEntity findByIdPlataformPay(Long idPlataformPay);

}