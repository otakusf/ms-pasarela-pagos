package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.EnrollmentProjection;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.EnrollmentStatusProjection;
import feign.Param;
import jakarta.persistence.QueryHint;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;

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

    @Query("""
                SELECT br FROM BannerRecordsEntity br
                JOIN FETCH br.billData bd
                JOIN FETCH bd.paymentOrder po
                WHERE bd.paymentOrder.idPaymentOrder IN :orderId
                AND br.estaActivo = 'S'
                ORDER BY COALESCE(br.fechaActualizacion, br.fechaCreacion) DESC
            """)
    List<BannerRecordsEntity> findBatchByOrderId(@Param("orderId") List<Long> orderId);

    @Query(nativeQuery = true, value = """
            select * from banner_records br where
                br.request_status = 200 and
                br.enrollment_request ->> 'crnCourse' = :crn and
                br.enrollment_request ->> 'program' = :programCode and
                br.enrollment_request ->> 'documentNumber' = :identification
            """)
    BannerRecordsEntity findOkayEnrollmentByIdentification(
            @Param("crn") String crn, @Param("programCode") String programCode,
            @Param("identification") String identification);

    @Query(value = """
            SELECT DISTINCT ON (pr.id_payment_order)
                (br.enrollment_response ->> 'id') as bannerId,
                (br.enrollment_request ->> 'program') as program,
                (br.enrollment_request ->> 'levelCode') as levelCode,
                br.fecha_creacion as fechaEnvio,
                (pr.payphone_res ->> 'document') as cardIdentification,
                (pr.payphone_res ->> 'optionalParameter4') as cardName,
                (br.enrollment_request ->> 'crnCourse') as crn,
                (pr.payphone_res ->> 'recap') as voucher,
                (pr.payphone_res ->> 'authorizationCode') as authorizationCode,
                bd.id_payment_order as gatewayOrderId,
                'payphone' as paymentMethod
            FROM banner_records br
            JOIN bill_data bd ON br.id_bill_data = bd.id_bill_data
            JOIN payphone_record pr ON bd.id_payment_order = pr.id_payment_order
            WHERE :filterIds IS NULL
            OR (br.enrollment_response ->> 'id' IN (:filterIds))
            OR EXISTS (
                SELECT 1 FROM payment_order po
                WHERE po.id_payment_order = bd.id_payment_order
                AND po.identification IN (:filterIds)
            )
            """, nativeQuery = true)
    List<EnrollmentProjection> findEnrollmentPayphoneDetails(@Param("filterIds") List<String> filterIds);

    @Query(value = """
            SELECT DISTINCT ON (pt.payment_order_id)
                (br.enrollment_response ->> 'id') as bannerId,
                (br.enrollment_request ->> 'program') as program,
                (br.enrollment_request ->> 'levelCode') as levelCode,
                br.fecha_creacion as fechaEnvio,
                pt.valid_from  as cardIdentification,
                pt.account_holder as cardName,
                (br.enrollment_request ->> 'crnCourse') as crn,
                pt.reference_number as voucher,
                bd.id_payment_order  as authorizationCode,
                bd.id_payment_order  as gatewayOrderId,
                'transferencia' as paymentMethod
            FROM banner_records br
            JOIN bill_data bd ON br.id_bill_data = bd.id_bill_data
            JOIN payment_transfer pt ON bd.id_payment_order = pt.payment_order_id
            WHERE :filterIds IS NULL
            OR (br.enrollment_response ->> 'id' IN (:filterIds))
            OR EXISTS (
                SELECT 1 FROM payment_order po
                WHERE po.id_payment_order = bd.id_payment_order
                AND po.identification IN (:filterIds)
            )
            """, nativeQuery = true)
    List<EnrollmentProjection> findEnrollmentTransferDetails(@Param("filterIds") List<String> filterIds);

    @Query("""
            SELECT
                FUNCTION('jsonb_extract_path', br.enrollmentResponse, 'id') as bannerId,
                FUNCTION('jsonb_extract_path', br.enrollmentBannerDto, 'program') as program,
                FUNCTION('jsonb_extract_path', br.enrollmentBannerDto, 'levelCode') as levelCode,
                FUNCTION('jsonb_extract_path', br.enrollmentBannerDto, 'crnCourse') as crn,
                FUNCTION('jsonb_extract_path', br.enrollmentResponse, 'receiptNo') as receiptNo,
                FUNCTION('jsonb_extract_path', br.enrollmentResponse, 'payOrder') as payOrder,
                br.requestStatus as status,
                bd.paymentOrder.idPaymentOrder as gatewayOrderId
            FROM BannerRecordsEntity br
            JOIN BillDataEntity bd ON br.billData.idBillData = bd.idBillData
            WHERE :filterIds IS NULL OR bd.paymentOrder.idPaymentOrder IN :filterIds
            """)
    List<EnrollmentStatusProjection> findEnrollmentStatusDetailsByIds(@Param("filterIds") List<Long> filterIds);

}
