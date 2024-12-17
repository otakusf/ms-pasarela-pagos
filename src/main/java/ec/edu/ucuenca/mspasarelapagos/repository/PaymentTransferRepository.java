package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
     * @param idPayment
     * @return PaymentCouponEntity
     */
    @Query(value = "SELECT * FROM payment_transfer WHERE payment_id = :idPayment and esta_activo='S'", nativeQuery = true)
    PaymentTransferEntity findPaymentTransferByIdPayment(@Param("idPayment") Long idPayment);

}
