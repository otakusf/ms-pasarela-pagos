package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Class repository of payment coupon
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface PaymentTransferRepository extends JpaRepository<PaymentTransferEntity, Long> {

    /**
     * Method to find a payment coupon by payment id
     * 
     * @param idPaymentOrder
     * @return PaymentCouponEntity
     */
    @Query(value = "SELECT * FROM payment_transfer WHERE payment_order_id = :idPaymentOrder AND esta_activo = 'S'", nativeQuery = true)
    Optional<PaymentTransferEntity> findPaymentTransferByIdPayment(@Param("idPaymentOrder") Long idPaymentOrder);

    /**
     * Method to find a payment coupon by payment id
     *
     * @param idPaymentOrder
     * @return PaymentCouponEntity
     */
    @Query(value = "SELECT image_id FROM payment_transfer WHERE payment_order_id = :idPaymentOrder AND esta_activo = 'S'", nativeQuery = true)
    String getImageId(@Param("idPaymentOrder") Long idPaymentOrder);

    /**
     * Method to find a payment transfer by payment order entity
     * 
     * @param paymentOrderEntity the related payment order entity
     * @return PaymentTransferEntity
     */
    Optional<PaymentTransferEntity> findByPaymentOrder(PaymentOrderEntity paymentOrderEntity);

    @Query(value = """
                FROM  PaymentTransferEntity pt
                WHERE pt.paymentOrder IN :paymentOrderEntity
                AND pt.estaActivo = 'S'
            """)
    List<PaymentTransferEntity> findAllByPaymentOrder(List<PaymentOrderEntity> paymentOrderEntity);

}
