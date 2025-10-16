package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PayphoneRecordEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

        @Query(nativeQuery = true, value = "select *  FROM payphone_record pr WHERE pr.esta_activo = 'S'"
                        + "AND pr.id_payment_order = :orderId AND (:status IS null or pr.payphone_res ->> 'transactionStatus' = :status) ")
        List<PayphoneRecordEntity> findByPaymentOrderIdAndStatus(@Param("orderId") Long orderId,
                        @Param("status") String status);

        @Query(nativeQuery = true, value = "select *  FROM payphone_record pr WHERE pr.esta_activo = 'S'"
                        + "AND pr.id_payment_order in :orders AND (:status IS null or pr.payphone_res ->> 'transactionStatus' = :status) ")
        List<PayphoneRecordEntity> bulkFindByPaymentOrderIdAndStatus(@Param("orders") List<Long> orders,
                        @Param("status") String status);

        @Query(nativeQuery = true, value = """
                        select
                                *
                        from payphone_record pr
                        where
                        pr.id_payphone = :payphoneId and
                        pr.payphone_res ->> 'transactionStatus' = 'Approved'""")
        List<PayphoneRecordEntity> findOkByPayphoneId(@Param("payphoneId") Long payphoneId);

}
