package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrderEntity, Long> {
    /**
     * Busca una PaymentOrderEntity por su publicCode.
     *
     * @param publicCode el código público de la orden de pago.
     * @return un Optional que contiene la PaymentOrderEntity si se encuentra, o vacío si no existe.
     */
    Optional<PaymentOrderEntity> findByPublicCode(String publicCode);


    @Query("""
        SELECT po FROM PaymentOrderEntity po
        WHERE po.paymentOrderStatus = 'PENDING'
        AND po.identification = :identification
        AND po.idPaymentOrder IN (
            SELECT p.paymentOrder.idPaymentOrder FROM PaymentEntity p
            WHERE p.origin.id = 1
            GROUP BY p.paymentOrder.idPaymentOrder
            HAVING COUNT(DISTINCT p.origin.id) = 1
        )
    """)
    List<PaymentOrderEntity> findAllWithPaymentsOnlyContinuingEducation(
            @Param("identification") String identification
    );
}
