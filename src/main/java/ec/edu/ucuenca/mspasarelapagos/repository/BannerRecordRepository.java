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
public interface BannerRecordRepository extends JpaRepository<BannerRecordsEntity, Long> {

    // Listar todos las cuentas bancarias que no han sido eliminadas logicamente

    /**
     * method for find all bank accounts active
     * 
     * @return
     */

    @Query("FROM BannerRecordsEntity b WHERE b.estaActivo = 'S' AND b.billData.idBillData = :idBillData ")
    BannerRecordsEntity findByBillDataId(@Param("idBillData") long idBillData);

    // Sometimes I do regret linking the banner record with the bill data.... but
    // otherwise I must add other validations in the service
    @Query(nativeQuery = true, value = "select br.* from"
            + " (select * from bill_data bd where bd.id_payment_order = :orderId ) bd "
            + "join banner_records br on br.id_bill_data = bd.id_bill_data")
    List<BannerRecordsEntity> findByOrderId(@Param("orderId") long orderId);

}
