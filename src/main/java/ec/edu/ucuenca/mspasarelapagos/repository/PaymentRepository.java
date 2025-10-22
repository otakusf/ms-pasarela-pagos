package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Class repository of CouponEntity
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
        /**
         * Method that return list of payments pending find by identification
         * 
         * @param identification
         * @return List paymentEntity
         */
        @Query("FROM PaymentEntity p WHERE p.estaActivo = 'S' AND p.paymentStatus!='COMPLETED' AND p.paymentStatus!='REJECTED' AND p.paymentStatus!='CANCELED' AND p.identification = :identification AND CURRENT_DATE <= p.vigent")
        List<PaymentEntity> ListAllPaymentsPending(@Param("identification") String identification);

        /**
         * Method that return list all payments find by range of days
         * 
         * @param firstDate
         * @param secondDate
         * @return paymentEntity
         */
        @Query(value = "select * from payment where esta_activo ='S' and CURRENT_DATE<=DATE(vigent) and DATE(fecha_creacion)>= DATE(:firstDay) and DATE(fecha_creacion)<= DATE(:secondDay)", nativeQuery = true)
        List<PaymentEntity> ListAllPaymentsByDayRange(@Param("firstDay") LocalDateTime firstDate,
                        @Param("secondDay") LocalDateTime secondDate);

        @Query(value = "select * from payment where esta_activo ='S' and payment_status != 'CANCELED' and CURRENT_DATE<=DATE(vigent) and DATE(fecha_creacion)>= DATE(:firstDay) and DATE(fecha_creacion)<= DATE(:secondDay)", nativeQuery = true)
        List<PaymentEntity> ListAllPaymentsByDayRangeNoCanceled(@Param("firstDay") LocalDateTime firstDate,
                        @Param("secondDay") LocalDateTime secondDate);

        /**
         * Method that return Payment by idPayment
         * 
         * @param idPayment
         * @return paymentEntity
         */
        @Query(value = "SELECT * FROM Payment WHERE id_payment = :idPayment AND esta_activo = 'S' AND CURRENT_DATE <= DATE(vigent)", nativeQuery = true)
        PaymentEntity findByIdPayment(Long idPayment);

        @Query(value = "SELECT * FROM Payment WHERE id_payment = :idPayment AND esta_activo = 'S' ", nativeQuery = true)
        PaymentEntity findByIdPaymentIgnoreCurrent(Long idPayment);

        /**
         * Method that return Payment find by idPerson
         * 
         * @param idPerson
         * @param status
         * @return paymentEntity
         */
        @Query(value = "SELECT * FROM payment WHERE person_id = :idPerson AND esta_activo = 'S' AND CURRENT_DATE <= vigent and payment_status=:status", nativeQuery = true)
        PaymentEntity findPaymentByIdPersonAndVigent(@Param("idPerson") String idPerson,
                        @Param("status") String status);

        /**
         * Method lists all payments that are active and that are valid
         * 
         * @return paymentEntity
         */
        @Query(value = "select * from payment p where esta_activo ='S' and CURRENT_DATE<=vigent and CURRENT_DATE>=fecha_creacion", nativeQuery = true)
        List<PaymentEntity> ListAllPaymentsByCurrentDay();

        /**
         * Method that return Payment by publicCode
         * 
         * @param publicCode
         * @return paymentEntity
         */
        PaymentEntity findByPublicCode(String publicCode);

        // @Query(value = "select * from payment p where esta_activo ='S' and
        // product_id=:idProduct", nativeQuery = true)
        // List<PaymentEntity> ListPaymentsByIdCourse(@Param("idProduct") String
        // idProduct);

        @Query(value = "select p from PaymentEntity p where p.estaActivo ='S' and p.product = :virtualKey")
        List<PaymentEntity> ListPaymentsByVirtualKey(@Param("virtualKey") ProductVirtualKeyEntity virtualKey);

        @Query(value = "select p from PaymentEntity p where p.estaActivo ='S' and p.product = :virtualKey and p.identification = :identification")
        List<PaymentEntity> listPaymentsByIdentificationAndVirtualKey(@Param("identification") String identification,
                        @Param("virtualKey") ProductVirtualKeyEntity virtualKey);

        /**
         * Method that returns payments by identification where PaymentStatus is
         * PENDING,
         * and the associated PaymentOrderEntity is not in PENDING status.
         *
         * @param identification
         * @return List of PaymentEntity
         */
        @Query("SELECT p FROM PaymentEntity p " +
                        "LEFT JOIN p.paymentOrder po " +
                        "WHERE p.estaActivo = 'S' " +
                        "AND p.paymentStatus = ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.PENDING " +
                        "AND p.identification = :identification " +
                        "AND p.vigent >= CURRENT_DATE " +
                        "AND (p.paymentOrder IS NULL OR po.paymentOrderStatus <> ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus.COMPLETED)")
        List<PaymentEntity> findPendingPaymentsByIdentification(@Param("identification") String identification);

        @Query("SELECT p FROM PaymentEntity p WHERE p.publicCode IN :publicCodes")
        List<PaymentEntity> findByPublicCodeIn(@Param("publicCodes") List<String> publicCodes);

        /**
         * Busca los PaymentEntity cuyo id está en una lista de ids.
         *
         * @param ids Lista de IDs de los PaymentEntity.
         * @return Lista de PaymentEntity encontrados.
         */
        @Query("SELECT p FROM PaymentEntity p WHERE p.idPayment IN :ids AND p.estaActivo = 'S' ")
        List<PaymentEntity> findByIdPaymentIn(@Param("ids") List<Long> ids);

        @Query("SELECT p FROM PaymentEntity p WHERE p.paymentStatus NOT IN (" +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.CANCELED, " +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.COMPLETED, " +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.REJECTED, " +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.REVIEW, " +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.ON_APPEAL, " +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.APPEAL_UNDER_REVIEW, " +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.REVERSED) " +
                        "AND p.vigent < CURRENT_DATE")
        List<PaymentEntity> findExpiredPayments();

        // @Query(value = """
        // SELECT p.* FROM payment p
        // JOIN (
        // SELECT * FROM payment_configuration pc
        // WHERE pc.config @> CAST(:config AS jsonb)
        // ) pc ON p.id_payment = pc.payment_id
        // WHERE p.payment_status IN ('PENDING','REVIEW', 'COMPLETED',
        // 'APPEAL_UNDER_REVIEW', 'ON_APPEAL')
        // AND p.identification = :identification
        // AND p.product_id = :productId
        // """, nativeQuery = true)
        // List<PaymentEntity> findPaymentsByIdentificationAndProductId(String
        // identification, String productId,
        // String config);
        // @Query(value = """
        // SELECT p.* FROM payment p
        // WHERE p.payment_status IN ('PENDING','REVIEW', 'COMPLETED',
        // 'APPEAL_UNDER_REVIEW', 'ON_APPEAL')
        // AND p.identification = :identification
        // AND p.product_id = :productId
        // """, nativeQuery = true)
        // List<PaymentEntity> findPaymentsByIdentificationAndProductId(String
        // identification, String productId);

        @Query("SELECT p FROM PaymentEntity p WHERE p.paymentStatus IN(" +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.REVIEW, " +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.ON_APPEAL, " +
                        "ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus.APPEAL_UNDER_REVIEW) " +
                        "AND p.product = :product ")
        List<PaymentEntity> findPaymentsByProductAndStatus(ProductVirtualKeyEntity product);
}
