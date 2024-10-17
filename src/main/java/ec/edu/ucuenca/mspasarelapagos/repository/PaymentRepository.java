package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<PaymentEntity,Long> {
    @Query("FROM PaymentEntity p WHERE p.estaActivo = 'S' AND p.PaymentStatus=1 AND p.identification = :identification AND CURRENT_DATE <= p.vigent")
    List<PaymentEntity> ListAllPaymentsPending(@Param("identification") String identification);

    @Query(value = "WITH LastTransactionDay AS (" +
            "    SELECT DATE(fecha_creacion) AS last_day " +
            "    FROM payment " +
            "    WHERE identification = :identification " +
            "    ORDER BY fecha_creacion DESC " +
            "    LIMIT 1 " +
            ") " +
            "SELECT * FROM payment " +
            "WHERE identification = :identification " +
            "AND esta_activo ='S'"+
            "AND DATE(fecha_creacion) = (SELECT last_day FROM LastTransactionDay)",
            nativeQuery = true)
    List<PaymentEntity> ListAllPaymentOneDay(@Param("identification") String identification);

    @Query(value = "WITH LastTransactionDay AS (" +
            "    SELECT DATE(fecha_creacion) AS last_day " +
            "    FROM payment " +
            "    WHERE identification = :identification " +
            "    ORDER BY fecha_creacion DESC " +
            "    LIMIT 1 " +
            ") " +
            "SELECT * FROM payment " +
            "WHERE identification = :identification " +
            "AND esta_activo ='S'"+
            "AND PAYMENT_STATUS_ID = :idStatusPayment " +
            "AND DATE(fecha_creacion) = (SELECT last_day FROM LastTransactionDay)",
            nativeQuery = true)
    List<PaymentEntity> ListAllPaymentOneDayByStatus(@Param("identification") String identification, @Param("idStatusPayment") Long idStatusPayment);

    @Query(value = "select * from payment where esta_activo ='S' and CURRENT_DATE<=vigent and fecha_creacion>= :firstDay and fecha_creacion<= :secondDay",
            nativeQuery = true)
    List<PaymentEntity> ListAllPaymentsByDayRange(@Param("firstDay") LocalDateTime firstDate,@Param("secondDay") LocalDateTime secondDate);


    @Query(value = "SELECT * FROM Payment WHERE id_payment = :idPayment AND esta_activo = 'S' AND CURRENT_DATE <= vigent",nativeQuery = true)
    PaymentEntity findByIdPayment(Long idPayment);

    @Query(value = "SELECT * FROM payment WHERE person_id = :idPerson AND esta_activo = 'S' AND CURRENT_DATE <= vigent and payment_status_id=:idStatus",
            nativeQuery = true)
    PaymentEntity findPaymentByIdPersonAndVigent(@Param("idPerson") String idPerson, @Param("idStatus") Long idStatus);

    @Query(value = "select * from payment p where esta_activo ='S' and CURRENT_DATE<=vigent and CURRENT_DATE>=fecha_creacion",
            nativeQuery = true)
    List<PaymentEntity> ListAllPaymentsByCurrentDay();

    PaymentEntity findByPublicCode(String publicCode);
}