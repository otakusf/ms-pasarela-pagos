package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PayphoneRecordEntity;
import feign.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

/**
 * Class repository of BankAccountEntity
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface PayphoneRecordRepository extends JpaRepository<PayphoneRecordEntity, Long> {

    // Listar todos las cuentas bancarias que no han sido eliminadas logicamente

    /**
     * method for find all bank accounts active
     * 
     * @return
     */

    @Query("FROM PayphoneRecordEntity pr WHERE pr.estaActivo = 'S' AND pr.clientTxId= :clientTxId")
    PayphoneRecordEntity findByClientTxId(@Param("clientTxId") String clientTxId);

    @Query("FROM PayphoneRecordEntity pr WHERE pr.estaActivo = 'S' AND pr.id = :idPayphoneRecord")
    PayphoneRecordEntity findByIdPayphoneRecord(@Param("idPayphoneRecord") Long idPayphoneRecord);

    @Query("FROM PayphoneRecordEntity pr WHERE pr.estaActivo = 'S' AND pr.idPayphone= :idPayphone")
    PayphoneRecordEntity findByPayphoneId(@Param("idPayphone") BigInteger idPayphone);

}
