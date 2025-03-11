package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import feign.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigInteger;
import java.util.List;

/**
 * Class repository of BankAccountEntity
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface BannerRecordRepository extends JpaRepository<BannerRecordsEntity, BigInteger> {

    // Listar todos las cuentas bancarias que no han sido eliminadas logicamente

    /**
     * method for find all bank accounts active
     * 
     * @return
     */

    @Query("FROM BannerRecordsEntity b WHERE b.estaActivo = 'S' AND b.billData.idBillData = :idBillData ")
    BannerRecordsEntity findByCourseIdAndCoupon(@Param("idBillData") BigInteger idBillData);

}
