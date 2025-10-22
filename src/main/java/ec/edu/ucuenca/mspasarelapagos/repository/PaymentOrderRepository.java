package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrderEntity, Long> {
        /**
         * Busca una PaymentOrderEntity por su publicCode.
         *
         * @param publicCode el código público de la orden de pago.
         * @return un Optional que contiene la PaymentOrderEntity si se encuentra, o
         *         vacío si no existe.
         */
        @Query("SELECT po FROM PaymentOrderEntity po WHERE po.estaActivo = 'S' AND po.publicCode = :publicCode")
        Optional<PaymentOrderEntity> findByPublicCode(String publicCode);

        @Query("SELECT po FROM PaymentOrderEntity po " +
                        "WHERE po.paymentOrderStatus IN :statuses " +
                        "AND po.identification = :identification " +
                        "AND po.idPaymentOrder IN (" +
                        "SELECT p.paymentOrder.idPaymentOrder " +
                        "FROM PaymentEntity p " +
                        "WHERE p.origin.id = 1 " +
                        "GROUP BY p.paymentOrder.idPaymentOrder " +
                        "HAVING COUNT(DISTINCT p.origin.id) = 1" +
                        ")")
        List<PaymentOrderEntity> findAllWithPaymentsOnlyContinuingEducation(
                        @Param("identification") String identification,
                        @Param("statuses") List<PaymentOrderStatus> statuses);

        @Query("SELECT po FROM PaymentOrderEntity po WHERE po.identification = :identification")
        List<PaymentOrderEntity> findByIdentification(@Param("identification") String identification);

        @Query("SELECT po FROM PaymentOrderEntity po WHERE po.identification = :identification AND po.paymentOrderStatus = :status")
        List<PaymentOrderEntity> findByIdentificationAndStatus(@Param("identification") String identification,
                        @Param("status") PaymentOrderStatus status);

        @Query("SELECT po FROM PaymentOrderEntity po WHERE po.paymentOrderStatus = :status")
        List<PaymentOrderEntity> findByStatus(@Param("status") PaymentOrderStatus status);

        @Query("SELECT po FROM PaymentOrderEntity po WHERE po.estaActivo = 'S' AND po.fechaCreacion BETWEEN :start AND :end")
        List<PaymentOrderEntity> findByDateRange(@Param("start") Date start, @Param("end") Date end);

        @Query(nativeQuery = true, value = "SELECT po.* FROM payment_order po join payment p on p.payment_order_id = po.id_payment_order WHERE po.esta_activo = 'S' and p.id_payment = :paymentId")
        List<PaymentOrderEntity> findByPaymentId(@Param("paymentId") Long paymentId);

        @Query(nativeQuery = true, value = "SELECT po.* FROM payment_order po WHERE po.esta_activo = 'S' and po.id_payment_order= :paymentOrderId")
        Optional<PaymentOrderEntity> findByPaymentOrderId(@Param("paymentOrderId") Long paymentOrderId);

        @Query(nativeQuery = true, value = "SELECT * FROM payment_order po WHERE po.esta_activo = 'S' and po.fecha_creacion BETWEEN :start AND :end AND po.payment_order_status IN :status")
        List<PaymentOrderEntity> findByDateRangeAndStatus(@Param("start") Date start,
                        @Param("end") Date end, @Param("status") List<String> status);

        @Query(nativeQuery = true, value = """
                        SELECT po.*
                        FROM payment_order po
                        JOIN (
                            SELECT payment_order_id
                            FROM payment
                            WHERE origin_id = :originId
                              AND esta_activo = 'S'
                        ) p ON po.id_payment_order = p.payment_order_id
                        WHERE po.esta_activo = 'S'
                          AND po.fecha_creacion BETWEEN :start AND :end
                          AND po.payment_order_status IN (:status)
                        """)
        List<PaymentOrderEntity> findByDateRangeAndStatusWithOrigin(
                        @Param("start") Date start,
                        @Param("end") Date end,
                        @Param("status") List<String> status,
                        @Param("originId") Long originId);

        @Query("SELECT po FROM PaymentOrderEntity po WHERE po.fechaCreacion BETWEEN :start AND :end AND po.identification = :identification")
        List<PaymentOrderEntity> findByDateRangeAndIdentification(@Param("start") Date start,
                        @Param("end") Date end, @Param("identification") String identification);

        @Query("SELECT po FROM PaymentOrderEntity po WHERE po.fechaCreacion BETWEEN :start AND :end AND po.identification = :identification AND po.paymentOrderStatus = :status")
        List<PaymentOrderEntity> findByDateRangeIdentificationAndStatus(@Param("start") Date start,
                        @Param("end") Date end, @Param("identification") String identification,
                        @Param("status") PaymentOrderStatus status);

        @Query("SELECT po FROM PaymentOrderEntity po WHERE po.fechaCreacion BETWEEN :start AND :end AND po.paymentOrderStatus = :status AND po.plataformPay.id = :idTypePlataformPay")
        List<PaymentOrderEntity> findByDateRangeStatusAndPlataformPay(@Param("start") Date start,
                        @Param("end") Date end, @Param("status") PaymentOrderStatus status,
                        @Param("idTypePlataformPay") Long idTypePlataformPay);

        @Query("SELECT po FROM PaymentOrderEntity po WHERE po.fechaCreacion BETWEEN :start AND :end AND po.identification = :identification AND po.paymentOrderStatus = :status AND po.plataformPay.id = :idTypePlataformPay")
        List<PaymentOrderEntity> findByDateRangeIdentificationStatusAndPlataformPay(@Param("start") Date start,
                        @Param("end") Date end, @Param("identification") String identification,
                        @Param("status") PaymentOrderStatus status,
                        @Param("idTypePlataformPay") Long idTypePlataformPay);

        @Query("SELECT po FROM PaymentOrderEntity po JOIN po.payments p WHERE p.product = :product AND po.paymentOrderStatus = :status AND po.identification = :identification")
        List<PaymentOrderEntity> findByIdentificationAndProductIdAndStatus(
                        @Param("identification") String identification,
                        @Param("product") ProductVirtualKeyEntity product,
                        @Param("status") PaymentOrderStatus status);

        // @Query(nativeQuery = true, value = """
        // SELECT po.*
        // FROM payment_order po
        // JOIN (
        // SELECT payment_order_id
        // FROM payment
        // WHERE origin_id = :originId
        // AND esta_activo = 'S'
        // ) p ON po.id_payment_order = p.payment_order_id
        // WHERE po.esta_activo = 'S'
        // AND ( po.payment_order_status = ANY(:paymentStatus))
        // AND (:idPlatform IS NULL OR po.id_plataform_pay = :idPlatform)
        // AND po.fecha_creacion BETWEEN :startDate AND :endDate
        // """)
        // List<PaymentOrderEntity> findFilteredPaymentsReportWithStatusAndOrigin(
        // @Param("paymentStatus") List<String> paymentStatus,
        // @Param("idPlatform") Long idPlatform,
        // @Param("startDate") Date startDate,
        // @Param("endDate") Date endDate,
        // @Param("originId") Long originId);
        //
        // @Query(nativeQuery = true, value = """
        // SELECT po.*
        // FROM payment_order po
        // JOIN (
        // SELECT payment_order_id
        // FROM payment
        // WHERE origin_id = :originId
        // AND esta_activo = 'S'
        // ) p ON po.id_payment_order = p.payment_order_id
        // WHERE po.esta_activo = 'S'
        // AND (:idPlatform IS NULL OR po.id_plataform_pay = :idPlatform)
        // AND po.fecha_creacion BETWEEN :startDate AND :endDate
        // """)
        // List<PaymentOrderEntity> findFilteredPaymentsReportWithOrigin(
        // @Param("idPlatform") Long idPlatform,
        // @Param("startDate") Date startDate,
        // @Param("endDate") Date endDate,
        // @Param("originId") Long originId);
        //
        // @Query("SELECT p FROM PaymentOrderEntity p WHERE " +
        // "(p.paymentOrderStatus in :paymentStatus) AND " +
        // "(:idPlatform IS NULL OR p.plataformPay.idPlataformPay = :idPlatform) AND " +
        // " p.fechaCreacion BETWEEN :startDate AND :endDate ")
        // List<PaymentOrderEntity> findFilteredPaymentsReportWithStatus(
        // @Param("paymentStatus") List<String> paymentStatus,
        // @Param("idPlatform") Long idPlatform,
        // @Param("startDate") Date startDate,
        // @Param("endDate") Date endDate);
        //
        // @Query("SELECT p FROM PaymentOrderEntity p WHERE " +
        // "(:idPlatform IS NULL OR p.plataformPay.idPlataformPay = :idPlatform) AND " +
        // " p.fechaCreacion BETWEEN :startDate AND :endDate ")
        // List<PaymentOrderEntity> findFilteredPaymentsReport(
        // @Param("idPlatform") Long idPlatform,
        // @Param("startDate") Date startDate,
        // @Param("endDate") Date endDate);

}
