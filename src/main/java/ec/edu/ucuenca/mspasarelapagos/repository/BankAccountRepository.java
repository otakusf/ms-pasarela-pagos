package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
/**
 * Class repository of BankAccountEntity
 * @author mayra.llanos
 * @version 1.0
 */
public interface BankAccountRepository extends JpaRepository<BankAccountEntity, Long>{

    //Listar todos las cuentas bancarias que no han sido eliminadas logicamente

    /**
     * method for find all bank accounts active
     * @return
     */
    List<BankAccountEntity> findByActiveTrue();
    
}
