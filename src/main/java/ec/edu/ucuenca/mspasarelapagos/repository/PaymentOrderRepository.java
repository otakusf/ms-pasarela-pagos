package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrderEntity, Long> {
    /**
     * Busca una PaymentOrderEntity por su publicCode.
     *
     * @param publicCode el código público de la orden de pago.
     * @return un Optional que contiene la PaymentOrderEntity si se encuentra, o vacío si no existe.
     */
    Optional<PaymentOrderEntity> findByPublicCode(String publicCode);
}
