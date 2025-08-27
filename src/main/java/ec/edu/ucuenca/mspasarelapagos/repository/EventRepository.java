package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.model.projections.BreakPaymentProjection;
import feign.Param;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Class repository of origin
 * 
 * @author david.penafiel
 * @version 1.0
 */
public interface EventRepository extends JpaRepository<EventEntity, Long> {

    @Query("""
                SELECT new ec.edu.ucuenca.mspasarelapagos.model.projections.BreakPaymentProjection(p.paymentOrder.idPaymentOrder, p.idPayment)
                FROM PaymentEntity p
                WHERE p IN (
                    SELECT e.payment FROM EventEntity e
                    WHERE e.virtualKey= :productKey
                      AND e.estaActivo = 'S'
                      AND NOT e.cleared
                      AND e.eventType = 'ENROLLENT_FAIL'
                ) AND p.estaActivo = 'S'
            """)
    List<BreakPaymentProjection> findBreakPaymentsByProductKey(@Param("productKey") ProductVirtualKeyEntity productKey);

    @Query("""
                SELECT e FROM EventEntity e
                WHERE e.virtualKey= :productKey
                    AND e.estaActivo = 'S'
                    AND NOT e.cleared
                    AND e.eventType = :eventType
            """)
    List<EventEntity> findByProductKeyAndEventType(@Param("productKey") ProductVirtualKeyEntity productKey,
            @Param("eventType") GatewayEventType eventType);

}
