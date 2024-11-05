package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<PaymentEntity,Long> {
    @Query("FROM PaymentEntity p WHERE p.estaActivo = 'S' AND p.paymentStatus='PENDING' AND p.identification = :identification AND CURRENT_DATE <= p.vigent")
    List<PaymentEntity> ListAllPaymentsPending(@Param("identification") String identification);

    @Query(value = "select * from payment where esta_activo ='S' and CURRENT_DATE<=vigent and fecha_creacion>= :firstDay and fecha_creacion<= :secondDay",
            nativeQuery = true)
    List<PaymentEntity> ListAllPaymentsByDayRange(@Param("firstDay") LocalDateTime firstDate,@Param("secondDay") LocalDateTime secondDate);

    @Query(value = "SELECT * FROM Payment WHERE id_payment = :idPayment AND esta_activo = 'S' AND CURRENT_DATE <= vigent",nativeQuery = true)
    PaymentEntity findByIdPayment(Long idPayment);

    @Query(value = "SELECT * FROM payment WHERE person_id = :idPerson AND esta_activo = 'S' AND CURRENT_DATE <= vigent and payment_status=:status",
            nativeQuery = true)
    PaymentEntity findPaymentByIdPersonAndVigent(@Param("idPerson") String idPerson, @Param("status") String status);

    @Query(value = "select * from payment p where esta_activo ='S' and CURRENT_DATE<=vigent and CURRENT_DATE>=fecha_creacion",
            nativeQuery = true)
    List<PaymentEntity> ListAllPaymentsByCurrentDay();

    PaymentEntity findByPublicCode(String publicCode);
}