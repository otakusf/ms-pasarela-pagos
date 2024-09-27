package ec.edu.ucuenca.mspasarelapagos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;

public interface BankAccountRepository extends JpaRepository<BankAccountEntity, Long>{

    //Listar todos las cuentas bancarias que no han sido eliminadas logicamente
    List<BankAccountEntity> findByActiveTrue();
    
}
