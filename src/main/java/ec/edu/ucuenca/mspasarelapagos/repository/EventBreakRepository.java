package ec.edu.ucuenca.mspasarelapagos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ec.edu.ucuenca.mspasarelapagos.model.entity.EventBreakerEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;

/**
 * Class repository of origin
 * 
 * @author david.penafiel
 * @version 1.0
 */
public interface EventBreakRepository extends JpaRepository<EventBreakerEntity, Long> {

  // This query relies on a partial index (see EventBreakEntity for details on the
  // index) to ensure uniquenes of uncleared, active events. If there is a
  // conflict we update the counter insted so its always up to date and
  // concurrency its not an issue.
  @Query(nativeQuery = true, value = """
          INSERT INTO public.event_breaker
            ( cleared, current_count, event_type, last_event_at, id_product_key, fecha_creacion, usuario_creacion, esta_activo, notified)
          VALUES
            (false, 1, :eventType , NOW(), :productVirtualKeyId, NOW(), :user, 'S', false)
          ON CONFLICT (id_product_key, event_type)
          WHERE cleared = false AND esta_activo = 'S'
          DO UPDATE SET
            current_count = event_breaker.current_count + 1,
            last_event_at = NOW(),
            notified = CASE
              WHEN event_breaker.current_count + 1 >= 3 AND NOT event_breaker.notified
              THEN true
              ELSE event_breaker.notified
            END,
            fecha_actualizacion = NOW(),
            usuario_actualizacion = :user
          RETURNING *
      """)
  EventBreakerEntity saveEventBreaker(String eventType, Long productVirtualKeyId, String user);

  @Query("FROM EventBreakerEntity e WHERE e.estaActivo = 'S' and not e.cleared and e.currentCount >= 3")
  List<EventBreakerEntity> findAll();

  @Query("FROM EventBreakerEntity e WHERE e.estaActivo = 'S' and not e.cleared and e.currentCount >= 3 and e.virtualKey in :keys")
  List<EventBreakerEntity> findByVirtualKey(List<ProductVirtualKeyEntity> keys);

  @Query("FROM EventBreakerEntity e WHERE e.estaActivo = 'S' and not e.cleared and e.currentCount >= 3 and e.virtualKey = :key")
  EventBreakerEntity findActiveByVirtualKey(ProductVirtualKeyEntity key);

  @Query("FROM EventBreakerEntity e WHERE e.estaActivo = 'S' and  e.idEventBreaker = :breakerId")
  EventBreakerEntity findByEventBrakerId(Long breakerId);
}
